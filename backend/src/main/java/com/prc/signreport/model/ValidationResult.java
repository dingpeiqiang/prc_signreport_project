package com.prc.signreport.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 校验结果
 * Validation Result
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否通过校验
     */
    private Boolean passed;

    /**
     * 校验消息
     */
    private String message;

    /**
     * 校验详情列表
     */
    private List<ValidationDetail> details;

    /**
     * 校验得分 (0-100)
     */
    private Integer score;

    /**
     * 创建通过的校验结果
     */
    public static ValidationResult pass(String message) {
        return ValidationResult.builder()
                .passed(true)
                .message(message)
                .score(100)
                .details(new ArrayList<>())
                .build();
    }

    /**
     * 创建失败的校验结果
     */
    public static ValidationResult fail(String message, List<ValidationDetail> details) {
        int score = Math.max(0, 100 - details.size() * 10);
        return ValidationResult.builder()
                .passed(false)
                .message(message)
                .score(score)
                .details(details)
                .build();
    }

    /**
     * 校验详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationDetail implements Serializable {
        /**
         * 字段名
         */
        private String field;

        /**
         * 错误类型 (ERROR/WARNING/INFO)
         */
        private String level;

        /**
         * 错误信息
         */
        private String message;

        /**
         * 建议
         */
        private String suggestion;
    }
}
