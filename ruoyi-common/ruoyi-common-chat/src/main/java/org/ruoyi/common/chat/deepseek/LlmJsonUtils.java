package org.ruoyi.common.chat.deepseek;

/**
 * 大模型返回JSON提取工具
 */
public final class LlmJsonUtils {

    private LlmJsonUtils() {
    }

    /**
     * 从模型返回文本中提取JSON对象/数组字符串（剥离markdown代码栅栏与前后缀文本）
     */
    public static String extractJson(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String stripped = text.trim();
        if (stripped.startsWith("```")) {
            int firstNewline = stripped.indexOf('\n');
            if (firstNewline >= 0) {
                stripped = stripped.substring(firstNewline + 1);
            }
            int fenceEnd = stripped.lastIndexOf("```");
            if (fenceEnd >= 0) {
                stripped = stripped.substring(0, fenceEnd);
            }
            stripped = stripped.trim();
        }
        int objStart = stripped.indexOf('{');
        int arrStart = stripped.indexOf('[');
        int start;
        if (objStart < 0) {
            start = arrStart;
        } else if (arrStart < 0) {
            start = objStart;
        } else {
            start = Math.min(objStart, arrStart);
        }
        if (start < 0) {
            return stripped;
        }
        int end = Math.max(stripped.lastIndexOf('}'), stripped.lastIndexOf(']'));
        if (end > start) {
            return stripped.substring(start, end + 1);
        }
        return stripped;
    }
}
