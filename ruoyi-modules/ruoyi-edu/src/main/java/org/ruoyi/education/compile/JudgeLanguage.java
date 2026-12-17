package org.ruoyi.education.compile;

import org.ruoyi.common.core.utils.StringUtils;

/**
 * 判分支持的开发语言。
 * <p>Java约定公开类名为Main；Python为解释执行，无编译步骤。</p>
 */
public enum JudgeLanguage {

    C("c", "C语言", "main.c"),
    CPP("cpp", "C++", "main.cpp"),
    JAVA("java", "Java", "Main.java"),
    PYTHON("python", "Python", "main.py");

    private final String code;
    private final String displayName;
    private final String sourceFile;

    JudgeLanguage(String code, String displayName, String sourceFile) {
        this.code = code;
        this.displayName = displayName;
        this.sourceFile = sourceFile;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    /**
     * 解析语言代码，未知/为空时回退为C。
     */
    public static JudgeLanguage of(String code) {
        if (StringUtils.isNotBlank(code)) {
            for (JudgeLanguage lang : values()) {
                if (lang.code.equalsIgnoreCase(code.trim())) {
                    return lang;
                }
            }
        }
        return C;
    }
}
