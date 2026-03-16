package com.prc.signreport.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 资费推荐结果实体
 * Tariff Recommendation Result Entity
 *
 * @author PRC
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TariffRecommendation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 推荐的资费 ID
     */
    private String tariffId;

    /**
     * 资费名称
     */
    private String tariffName;

    /**
     * 资费编码
     */
    private String tariffCode;

    /**
     * 推荐分数
     */
    private BigDecimal score;

    /**
     * 推荐理由
     */
    private String reason;

    /**
     * 匹配度
     */
    private BigDecimal matchRate;

    /**
     * 相似字段
     */
    private String similarFields;
}
