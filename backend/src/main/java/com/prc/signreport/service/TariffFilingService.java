package com.prc.signreport.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prc.signreport.entity.TariffFiling;
import com.prc.signreport.model.ValidationResult;

import java.util.List;
import java.util.Map;

/**
 * 资费备案服务接口
 * Tariff Filing Service Interface
 */
public interface TariffFilingService {

    /**
     * 根据 ID 查询备案
     */
    TariffFiling getById(Long id);

    /**
     * 根据业务编号查询备案
     */
    TariffFiling getByBusinessCode(String businessCode);

    /**
     * 分页查询备案列表
     */
    Page<TariffFiling> pageList(int pageNum, int pageSize, TariffFiling query);

    /**
     * 保存备案
     */
    boolean save(TariffFiling filing);

    /**
     * 更新备案
     */
    boolean update(TariffFiling filing);

    /**
     * 删除备案
     */
    boolean delete(Long id);

    /**
     * 提交审核
     */
    boolean submitForAudit(Long id);

    /**
     * 审核通过
     */
    boolean auditPass(Long id, String comment);

    /**
     * 审核拒绝
     */
    boolean auditReject(Long id, String comment);

    /**
     * 发布备案
     */
    boolean publish(Long id);

    /**
     * 实时校验单个备案信息
     */
    ValidationResult validateRealTime(TariffFiling filing);

    /**
     * 批量校验备案信息
     */
    Map<Long, ValidationResult> validateBatch(List<Long> ids);

    /**
     * 智能推荐 - 获取相似资费
     */
    List<TariffFiling> getRecommendations(String keyword);

    /**
     * 智能推荐 - 获取填写引导
     */
    Map<String, Object> getFilingGuidance(Integer tariffType);

    /**
     * 获取统计信息
     */
    Map<String, Object> getStatistics();
}
