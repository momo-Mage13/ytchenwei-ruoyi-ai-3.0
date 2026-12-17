package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 随堂测验提交对象
 */
@Data
public class EduQuizSubmitBo {

    /** 测验ID */
    @NotNull(message = "测验ID不能为空")
    private Long quizId;

    /** 作答列表 */
    @NotEmpty(message = "作答不能为空")
    private List<AnswerItem> answers;

    /**
     * 单题作答
     */
    @Data
    public static class AnswerItem {

        /** 题目ID */
        @NotNull(message = "题目ID不能为空")
        private Long questionId;

        /** 学生答案 */
        private String answer;
    }
}
