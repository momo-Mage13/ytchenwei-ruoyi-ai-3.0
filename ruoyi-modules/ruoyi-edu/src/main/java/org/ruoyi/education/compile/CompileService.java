package org.ruoyi.education.compile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 本地多语言编译运行服务（C:gcc / C++:g++ / Java:javac / Python:解释执行；Windows与Linux同构）。
 * <p>安全措施：每次编译独立临时目录、超时强杀进程、输出截断。</p>
 * <p>统一输出编码为UTF-8：gcc用-fexec-charset，Java加-Dstdout.encoding，Python设PYTHONIOENCODING。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompileService {

    private static final String EXE_FILE = isWindows() ? "main.exe" : "main";

    private final CompileProperties props;

    private final java.util.concurrent.ConcurrentHashMap<String, String> toolCache = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 指定语言的工具链是否可用（enabled且能定位到所需可执行文件）
     */
    public boolean available(JudgeLanguage language) {
        return switch (language) {
            case C -> resolveTool("gcc", props.getGccPath(), null) != null;
            case CPP -> resolveTool("g++", props.getGppPath(), this::gppFallback) != null;
            case JAVA -> resolveTool("javac", props.getJavacPath(), this::javacFallback) != null
                && resolveTool("java", props.getJavaPath(), this::javaFallback) != null;
            case PYTHON -> resolveTool("python", props.getPythonPath(), null) != null;
        };
    }

    /**
     * 可用语言的工具缺失提示（用于降级说明）。
     */
    public String unavailableMessage(JudgeLanguage language) {
        return "编译环境未配置（未找到" + toolName(language) + "），本次仅进行AI质量评分。";
    }

    private String toolName(JudgeLanguage language) {
        return switch (language) {
            case C -> "gcc";
            case CPP -> "g++";
            case JAVA -> "javac/java";
            case PYTHON -> "python";
        };
    }

    /**
     * 编译代码并生成运行命令。Python无编译步骤直接产出运行命令。
     * 返回结果含临时工作目录，用完须调用 {@link #cleanup}。
     */
    public CompileResult compile(JudgeLanguage language, String code) {
        if (!available(language)) {
            throw new ServiceException("编译环境未配置：未找到" + toolName(language)
                + "，请在服务器安装对应工具链或配置 edu.compile.*-path，当前将以纯AI评分。");
        }
        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("edu-judge-");
            Path source = workDir.resolve(language.getSourceFile());
            Files.writeString(source, code, StandardCharsets.UTF_8);

            if (language == JudgeLanguage.PYTHON) {
                List<String> command = new ArrayList<>();
                command.add(resolveTool("python", props.getPythonPath(), null));
                command.add(source.toAbsolutePath().toString());
                return CompileResult.success("", workDir, command);
            }
            if (language == JudgeLanguage.JAVA) {
                return compileJava(workDir, source);
            }
            return compileNative(language, workDir, source);
        } catch (IOException e) {
            cleanup(workDir);
            throw new ServiceException("编译环境异常：" + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            cleanup(workDir);
            throw new ServiceException("编译被中断");
        }
    }

    private CompileResult compileNative(JudgeLanguage language, Path workDir, Path source) throws IOException, InterruptedException {
        String compiler = language == JudgeLanguage.CPP
            ? resolveTool("g++", props.getGppPath(), this::gppFallback)
            : resolveTool("gcc", props.getGccPath(), null);
        Path exe = workDir.resolve(EXE_FILE);
        Process process = new ProcessBuilder(compiler, source.getFileName().toString(),
                "-o", EXE_FILE, "-fexec-charset=UTF-8")
            .directory(workDir.toFile())
            .redirectErrorStream(true)
            .start();
        String log;
        boolean finished = process.waitFor(props.getCompileTimeoutMs(), TimeUnit.MILLISECONDS);
        if (!finished) {
            process.destroyForcibly();
            cleanup(workDir);
            return CompileResult.fail("编译超时（超过" + props.getCompileTimeoutMs() + "毫秒），请检查代码中是否存在死循环或复杂模板。");
        }
        log = truncate(new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        if (process.exitValue() != 0 || !Files.exists(exe)) {
            cleanup(workDir);
            return CompileResult.fail(StringUtils.isBlank(log) ? "编译失败，未产生可执行文件。" : log);
        }
        List<String> command = List.of(exe.toAbsolutePath().toString());
        return CompileResult.success(log, workDir, command);
    }

    private CompileResult compileJava(Path workDir, Path source) throws IOException, InterruptedException {
        String javac = resolveTool("javac", props.getJavacPath(), this::javacFallback);
        // 强制英文诊断信息，避免Windows下GBK输出被按UTF-8误读
        Process process = new ProcessBuilder(javac, "-encoding", "UTF-8",
                "-J-Duser.language=en", "-J-Duser.country=US", source.getFileName().toString())
            .directory(workDir.toFile())
            .redirectErrorStream(true)
            .start();
        String log;
        boolean finished = process.waitFor(props.getCompileTimeoutMs(), TimeUnit.MILLISECONDS);
        if (!finished) {
            process.destroyForcibly();
            cleanup(workDir);
            return CompileResult.fail("编译超时（超过" + props.getCompileTimeoutMs() + "毫秒）。");
        }
        log = truncate(new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        if (process.exitValue() != 0) {
            cleanup(workDir);
            String hint = log.contains("class Main is public, should be declared in a file named")
                ? "\n提示：Java评测约定公开类名必须为 Main。"
                : "";
            return CompileResult.fail(StringUtils.isBlank(log) ? "编译失败。" : log + hint);
        }
        String java = resolveTool("java", props.getJavaPath(), this::javaFallback);
        List<String> command = List.of(java, "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
            "-cp", workDir.toAbsolutePath().toString(), "Main");
        return CompileResult.success(log, workDir, command);
    }

    /**
     * 运行编译产物并注入标准输入。输出超时截断保护。
     */
    public RunResult run(List<String> command, String stdinText) {
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            // Python强制UTF-8标准流，避免Windows下GBK中文比对失败
            builder.environment().put("PYTHONIOENCODING", "utf-8");
            builder.environment().put("PYTHONUTF8", "1");
            Process process = builder.start();
            CompletableFuture<String> stdoutFuture = readAsync(process.getInputStream());
            CompletableFuture<String> stderrFuture = readAsync(process.getErrorStream());
            if (stdinText != null) {
                process.getOutputStream().write(stdinText.getBytes(StandardCharsets.UTF_8));
            }
            process.getOutputStream().close();
            boolean finished = process.waitFor(props.getRunTimeoutMs(), TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                process.waitFor(2, TimeUnit.SECONDS);
                return RunResult.timeout();
            }
            String stdout = truncate(normalizeLineEndings(stdoutFuture.get(2, TimeUnit.SECONDS)));
            String stderr = truncate(normalizeLineEndings(stderrFuture.get(2, TimeUnit.SECONDS)));
            return RunResult.ok(stdout, stderr, process.exitValue());
        } catch (Exception e) {
            log.warn("运行评测程序异常: {}", e.getMessage());
            return RunResult.error("运行异常：" + e.getMessage());
        }
    }

    /**
     * 清理临时工作目录（尽力而为，文件被占用时静默跳过）
     */
    public void cleanup(Path workDir) {
        if (workDir == null || !Files.exists(workDir)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(workDir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (Exception e) {
            log.debug("临时目录清理失败: {}", workDir);
        }
    }

    // ================= 工具链解析（显式配置 → 专用兜底 → PATH → 常见目录） =================

    /**
     * 解析工具路径并缓存：找到缓存绝对路径，找不到缓存空串并按间隔重试（便于安装工具后免重启）。
     */
    String resolveTool(String name, String configuredPath, java.util.function.Supplier<String> fallback) {
        if (!props.isEnabled()) {
            return null;
        }
        String cacheKey = name.toLowerCase();
        String cached = toolCache.get(cacheKey);
        if (cached != null) {
            return cached.isEmpty() ? resolveFresh(name, configuredPath, fallback) : cached;
        }
        String resolved = resolveFresh(name, configuredPath, fallback);
        toolCache.put(cacheKey, resolved == null ? "" : resolved);
        return resolved;
    }

    private String resolveFresh(String name, String configuredPath, java.util.function.Supplier<String> fallback) {
        // 显式配置优先
        if (StringUtils.isNotBlank(configuredPath) && new File(configuredPath).isFile()) {
            return configuredPath;
        }
        // 专用兜底（如g++取gcc同目录、javac取当前JDK）
        if (fallback != null) {
            String path = fallback.get();
            if (path != null) {
                return path;
            }
        }
        // PATH探测
        String pathEnv = System.getenv("PATH");
        if (StringUtils.isNotBlank(pathEnv)) {
            for (String dir : pathEnv.split(File.pathSeparator)) {
                if (StringUtils.isBlank(dir)) {
                    continue;
                }
                File candidate = new File(dir, isWindows() ? name + ".exe" : name);
                if (candidate.isFile()) {
                    return candidate.getAbsolutePath();
                }
            }
        }
        return null;
    }

    /**
     * g++兜底：与gcc同目录（MinGW发行版通常同时带gcc与g++）
     */
    private String gppFallback() {
        String gcc = resolveTool("gcc", props.getGccPath(), null);
        if (gcc == null) {
            return null;
        }
        File sibling = new File(new File(gcc).getParentFile(), isWindows() ? "g++.exe" : "g++");
        return sibling.isFile() ? sibling.getAbsolutePath() : null;
    }

    /**
     * javac兜底：当前运行JDK的bin目录（本服务运行于JDK）
     */
    private String javacFallback() {
        File javac = new File(new File(System.getProperty("java.home"), "bin"),
            isWindows() ? "javac.exe" : "javac");
        return javac.isFile() ? javac.getAbsolutePath() : null;
    }

    private String javaFallback() {
        File java = new File(new File(System.getProperty("java.home"), "bin"),
            isWindows() ? "java.exe" : "java");
        return java.isFile() ? java.getAbsolutePath() : null;
    }

    private CompletableFuture<String> readAsync(InputStream stream) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                return "";
            }
        });
    }

    /**
     * Windows下MinGW程序stdout为文本模式会把\n翻译为\r\n，统一归一化为\n再比对
     */
    private String normalizeLineEndings(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    private String truncate(String text) {
        if (text == null) {
            return "";
        }
        int maxBytes = props.getMaxOutputKb() * 1024;
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (bytes.length <= maxBytes) {
            return text;
        }
        return new String(bytes, 0, maxBytes, StandardCharsets.UTF_8) + "\n...[输出超长已截断]";
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    /**
     * 编译结果：success时携带运行命令（工作目录用完须清理）
     */
    public record CompileResult(boolean success, String compileLog, Path workDir, List<String> runCommand) {

        static CompileResult success(String log, Path workDir, List<String> runCommand) {
            return new CompileResult(true, log, workDir, runCommand);
        }

        static CompileResult fail(String log) {
            return new CompileResult(false, log, null, null);
        }
    }

    /**
     * 运行结果
     */
    public record RunResult(boolean completed, boolean timedOut, String stdout, String stderr, int exitCode, String error) {

        static RunResult ok(String stdout, String stderr, int exitCode) {
            return new RunResult(true, false, stdout, stderr, exitCode, null);
        }

        static RunResult timeout() {
            return new RunResult(false, true, "", "", -1, null);
        }

        static RunResult error(String message) {
            return new RunResult(false, false, "", "", -1, message);
        }
    }
}
