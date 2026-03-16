package com.prc.signreport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资费备案实体类
 * Tariff Filing Entity
 *
 * @author PRC
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tariff_filing")
public class TariffFiling implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 资费名称
     */
    private String tariffName;

    /**
     * 资费编码
     */
    private String tariffCode;

    /**
     * 资费类型（1-标准资费 2-优惠资费 3-套餐资费 4-增值业务）
     */
    private Integer tariffType;

    /**
     * 所属业务（1-语音 2-短信 3-流量 4-宽带 5-增值业务）
     */
    private Integer businessType;

    /**
     * 标准价格
     */
    private BigDecimal standardPrice;

    /**
     * 优惠价格
     */
    private BigDecimal discountPrice;

    /**
     * 计费单位（1-分钟 2-条 3-MB 4-GB 5-月 6-年）
     */
    private Integer billingUnit;

    /**
     * 计费周期（1-一次性 2-按月 3-按年 4-按使用量）
     */
    private Integer billingCycle;

    /**
     * 生效日期
     */
    private LocalDateTime effectiveDate;

    /**
     * 失效日期
     */
    private LocalDateTime expiryDate;

    /**
     * 适用客户类型（1-个人 2-企业 3-全部）
     */
    private Integer customerType;

    /**
     * 适用省份
     */
    private String applicableProvince;

    /**
     * 资费说明
     */
    private String description;

    /**
     * 备注
     */
    private String remark;

    /**
     * 备案状态（0-草稿 1-待审核 2-审核通过 3-审核驳回 4-已发布）
     */
    private Integer filingStatus;

    /**
     * 稽核状态（0-未稽核 1-稽核中 2-稽核通过 3-稽核失败）
     */
    private Integer auditStatus;

    /**
     * 稽核结果
     */
    private String auditResult;

    /**
     * 推荐分数
     */
    private BigDecimal recommendScore;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建人 ID
     */
    private String createBy;

    /**
     * 创建人姓名
     */
    private String createByName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人 ID
     */
    private String updateBy;

    /**
     * 更新人姓名
     */
    private String updateByName;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标志（0-未删除 1-已删除）
     */
    @TableLogic
    private Integer deleted;
}
