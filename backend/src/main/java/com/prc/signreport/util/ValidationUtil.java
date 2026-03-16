package com.prc.signreport.util;

import com.prc.signreport.entity.TariffFiling;
import com.prc.signreport.model.ValidationResult;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 校验工具类
 * Validation Utility
 */
public class ValidationUtil {

    /**
     * 校验资费备案信息
     */
    public static ValidationResult validateFiling(TariffFiling filing) {
        List<ValidationResult.ValidationDetail> details = new ArrayList<>();
        boolean hasError = false;

        // 校验资费名称
        if (StringUtils.isBlank(filing.getTariffName())) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("tariffName")
                    .level("ERROR")
                    .message("资费名称不能为空")
                    .suggestion("请输入资费名称")
                    .build());
            hasError = true;
        } else if (filing.getTariffName().length() > 100) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("tariffName")
                    .level("WARNING")
                    .message("资费名称过长")
                    .suggestion("建议控制在 50 个字符以内")
                    .build());
        }

        // 校验资费类型
        if (filing.getTariffType() == null || filing.getTariffType() < 1 || filing.getTariffType() > 3) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("tariffType")
                    .level("ERROR")
                    .message("资费类型不正确")
                    .suggestion("请选择正确的资费类型：1-套餐 2-单项业务 3-增值业务")
                    .build());
            hasError = true;
        }

        // 校验标准资费
        if (filing.getStandardPrice() == null || filing.getStandardPrice().compareTo(BigDecimal.ZERO) <= 0) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("standardPrice")
                    .level("ERROR")
                    .message("标准资费必须大于 0")
                    .suggestion("请输入有效的资费金额")
                    .build());
            hasError = true;
        }

        // 校验优惠资费
        if (filing.getDiscountPrice() != null && filing.getDiscountPrice().compareTo(BigDecimal.ZERO) < 0) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("discountPrice")
                    .level("ERROR")
                    .message("优惠资费不能为负数")
                    .suggestion("请输入有效的优惠金额")
                    .build());
            hasError = true;
        }
        if (filing.getDiscountPrice() != null && filing.getStandardPrice() != null 
                && filing.getDiscountPrice().compareTo(filing.getStandardPrice()) > 0) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("discountPrice")
                    .level("ERROR")
                    .message("优惠资费不能高于标准资费")
                    .suggestion("请调整优惠资费金额")
                    .build());
            hasError = true;
        }

        // 校验计费单位
        if (filing.getBillingUnit() == null || filing.getBillingUnit() < 1 || filing.getBillingUnit() > 5) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("billingUnit")
                    .level("ERROR")
                    .message("计费单位不正确")
                    .suggestion("请选择正确的计费单位")
                    .build());
            hasError = true;
        }

        // 校验生效日期
        if (filing.getEffectiveDate() == null) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("effectiveDate")
                    .level("ERROR")
                    .message("生效日期不能为空")
                    .suggestion("请选择生效日期")
                    .build());
            hasError = true;
        }

        // 校验失效日期
        if (filing.getExpiryDate() != null && filing.getEffectiveDate() != null 
                && filing.getExpiryDate().isBefore(filing.getEffectiveDate())) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("expiryDate")
                    .level("ERROR")
                    .message("失效日期不能早于生效日期")
                    .suggestion("请调整失效日期")
                    .build());
            hasError = true;
        }

        // 校验用户类型
        if (filing.getUserType() == null || filing.getUserType() < 1 || filing.getUserType() > 3) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("userType")
                    .level("ERROR")
                    .message("用户类型不正确")
                    .suggestion("请选择正确的用户类型：1-个人 2-企业 3-全部")
                    .build());
            hasError = true;
        }

        // 校验适用地区
        if (StringUtils.isBlank(filing.getApplicableRegion())) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("applicableRegion")
                    .level("WARNING")
                    .message("未填写适用地区")
                    .suggestion("建议填写适用地区范围")
                    .build());
        }

        // 校验业务规则描述
        if (StringUtils.isBlank(filing.getBusinessRule())) {
            details.add(ValidationResult.ValidationDetail.builder()
                    .field("businessRule")
                    .level("WARNING")
                    .message("未填写业务规则描述")
                    .suggestion("建议详细描述业务规则")
                    .build());
        }

        // 生成校验结果
        if (hasError) {
            return ValidationResult.fail("校验未通过，存在错误需要修正", details);
        } else if (!details.isEmpty()) {
            return ValidationResult.builder()
                    .passed(true)
                    .message("校验通过，但存在警告信息")
                    .score(100 - details.size() * 5)
                    .details(details)
                    .build();
        } else {
            return ValidationResult.pass("校验通过，信息完整规范");
        }
    }

    /**
     * 校验业务编号格式
     */
    public static boolean validateBusinessCode(String businessCode) {
        if (StringUtils.isBlank(businessCode)) {
            return false;
        }
        // 格式：TF + 类型 + 时间戳 + 随机数
        return businessCode.matches("^TF[1-3]\\d{13}\\d{4}$");
    }

    /**
     * 校验日期是否有效
     */
    public static boolean validateDateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null) {
            return false;
        }
        if (end != null && end.isBefore(start)) {
            return false;
        }
        return true;
    }

    /**
     * 校验价格格式
     */
    public static boolean validatePrice(BigDecimal price) {
        if (price == null) {
            return false;
        }
        // 最多保留 2 位小数
        return price.scale() <= 2;
    }
}
