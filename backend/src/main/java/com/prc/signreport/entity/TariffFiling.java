package com.prc.signreport.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资费备案实体类
 * Tariff Filing Entity
 */
@Data
@TableName("tariff_filing")
public class TariffFiling implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务编号
     */
    private String businessCode;

    /**
     * 资费名称
     */
    private String tariffName;

    /**
     * 资费类型 (1-套餐 2-单项业务 3-增值业务)
     */
    private Integer tariffType;

    /**
     * 标准资费 (元)
     */
    private BigDecimal standardPrice;

    /**
     * 优惠资费 (元)
     */
    private BigDecimal discountPrice;

    /**
     * 计费单位 (1-元/分钟 2-元/条 3-元/MB 4-元/月 5-元/年)
     */
    private Integer billingUnit;

    /**
     * 生效日期
     */
    private LocalDateTime effectiveDate;

    /**
     * 失效日期
     */
    private LocalDateTime expiryDate;

    /**
     * 适用用户类型 (1-个人 2-企业 3-全部)
     */
    private Integer userType;

    /**
     * 适用地区
     */
    private String applicableRegion;

    /**
     * 业务规则描述
     */
    private String businessRule;

    /**
     * 备案状态 (0-草稿 1-待审核 2-审核通过 3-审核拒绝 4-已发布)
     */
    private Integer filingStatus;

    /**
     * 审核意见
     */
    private String auditComment;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    private String updater;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标志 (0-未删除 1-已删除)
     */
    @TableLogic
    private Integer deleted;

    /**
     * 备注
     */
    private String remark;
}
