package org.ruoyi.education.compile;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 编译判分配置（edu.compile.*）
 */
@Data
@Component
@ConfigurationProperties(prefix = "edu.compile")
public class CompileProperties {

    /** 是否启用本地编译判分（false或找不到工具链时降级为纯AI评分） */
    private boolean enabled = true;

    /** gcc可执行文件路径，留空则自动探测PATH及常见安装目录 */
    private String gccPath = "";

    /** g++可执行文件路径，留空则优先取gcc同目录下的g++，再探测PATH */
    private String gppPath = "";

    /** javac可执行文件路径，留空则探测PATH及当前JDK目录 */
    private String javacPath = "";

    /** java可执行文件路径，留空则探测PATH及当前JDK目录 */
    private String javaPath = "";

    /** python可执行文件路径，留空则探测PATH */
    private String pythonPath = "";

    /** 编译超时（毫秒） */
    private long compileTimeoutMs = 10_000;

    /** 单用例运行超时（毫秒） */
    private long runTimeoutMs = 5_000;

    /** 输出截断上限（KB） */
    private int maxOutputKb = 64;

    /** 综合分中客观分权重（%） */
    private double objectiveWeight = 60;

    /** 综合分中AI质量分权重（%） */
    private double aiWeight = 40;
}
