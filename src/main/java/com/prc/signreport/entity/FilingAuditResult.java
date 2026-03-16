package com.prc.signreport.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 备案稽核结果实体
 * Filing Audit Result Entity
 *
 * @author PRC
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilingAuditResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 资费 ID
     */
    private String tariffId;

    /**
     * 稽核是否通过
     */
    private Boolean passed;

    /**
     * 稽核分数（0-100）
     */
    private Integer score;

    /**
     * 稽核问题列表
     */
    private String[] issues;

    /**
     * 稽核建议
     */
    private String suggestion;

    /**
     * 稽核时间
     */
    private Long auditTime;
}
