package com.prc.signreport.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.prc.signreport.entity.TariffFiling;
import com.prc.signreport.mapper.TariffFilingMapper;
import com.prc.signreport.model.ValidationResult;
import com.prc.signreport.service.TariffFilingService;
import com.prc.signreport.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 资费备案服务实现类
 * Tariff Filing Service Implementation
 */
@Service
public class TariffFilingServiceImpl extends ServiceImpl<TariffFilingMapper, TariffFiling>
        implements TariffFilingService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_RECOMMEND_KEY = "filing:recommend:";
    private static final String REDIS_GUIDANCE_KEY = "filing:guidance:";

    @Override
    public TariffFiling getById(Long id) {
        return this.getById(id);
    }

    @Override
    public TariffFiling getByBusinessCode(String businessCode) {
        return baseMapper.selectByBusinessCode(businessCode);
    }

    @Override
    public Page<TariffFiling> pageList(int pageNum, int pageSize, TariffFiling query) {
        Page<TariffFiling> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TariffFiling> wrapper = new LambdaQueryWrapper<>();
        
        if (query != null) {
            if (StringUtils.isNotBlank(query.getTariffName())) {
                wrapper.like(TariffFiling::getTariffName, query.getTariffName());
            }
            if (query.getTariffType() != null) {
                wrapper.eq(TariffFiling::getTariffType, query.getTariffType());
            }
            if (query.getFilingStatus() != null) {
                wrapper.eq(TariffFiling::getFilingStatus, query.getFilingStatus());
            }
            if (query.getUserType() != null) {
                wrapper.eq(TariffFiling::getUserType, query.getUserType());
            }
        }
        
        wrapper.eq(TariffFiling::getDeleted, 0);
        wrapper.orderByDesc(TariffFiling::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(TariffFiling filing) {
        // 生成业务编号
        if (StringUtils.isBlank(filing.getBusinessCode())) {
            String businessCode = generateBusinessCode(filing.getTariffType());
            filing.setBusinessCode(businessCode);
        }
        filing.setFilingStatus(0); // 草稿状态
        filing.setDeleted(0);
        return super.save(filing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(TariffFiling filing) {
        filing.setUpdateTime(LocalDateTime.now());
        return super.updateById(filing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        TariffFiling filing = this.getById(id);
        if (filing != null) {
            filing.setDeleted(1);
            return super.updateById(filing);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitForAudit(Long id) {
        TariffFiling filing = this.getById(id);
        if (filing != null) {
            filing.setFilingStatus(1); // 待审核
            return super.updateById(filing);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditPass(Long id, String comment) {
        TariffFiling filing = this.getById(id);
        if (filing != null) {
            filing.setFilingStatus(2); // 审核通过
            filing.setAuditComment(comment);
            return super.updateById(filing);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditReject(Long id, String comment) {
        TariffFiling filing = this.getById(id);
        if (filing != null) {
            filing.setFilingStatus(3); // 审核拒绝
            filing.setAuditComment(comment);
            return super.updateById(filing);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publish(Long id) {
        TariffFiling filing = this.getById(id);
        if (filing != null) {
            filing.setFilingStatus(4); // 已发布
            return super.updateById(filing);
        }
        return false;
    }

    @Override
    public ValidationResult validateRealTime(TariffFiling filing) {
        return ValidationUtil.validateFiling(filing);
    }

    @Override
    public Map<Long, ValidationResult> validateBatch(List<Long> ids) {
        Map<Long, ValidationResult> results = new HashMap<>();
        for (Long id : ids) {
            TariffFiling filing = this.getById(id);
            if (filing != null) {
                results.put(id, ValidationUtil.validateFiling(filing));
            }
        }
        return results;
    }

    @Override
    public List<TariffFiling> getRecommendations(String keyword) {
        // 先从 Redis 缓存获取
        String cacheKey = REDIS_RECOMMEND_KEY + keyword;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (List<TariffFiling>) cached;
        }

        // 从数据库查询
        List<TariffFiling> recommendations = baseMapper.selectSimilarTariffs(keyword);
        
        // 缓存 10 分钟
        redisTemplate.opsForValue().set(cacheKey, recommendations, 10, TimeUnit.MINUTES);
        
        return recommendations;
    }

    @Override
    public Map<String, Object> getFilingGuidance(Integer tariffType) {
        // 先从 Redis 缓存获取
        String cacheKey = REDIS_GUIDANCE_KEY + (tariffType != null ? tariffType : "all");
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (Map<String, Object>) cached;
        }

        Map<String, Object> guidance = new HashMap<>();
        
        // 通用必填字段
        List<String> requiredFields = Arrays.asList(
            "tariffName", "tariffType", "standardPrice", 
            "billingUnit", "effectiveDate", "userType"
        );
        guidance.put("requiredFields", requiredFields);

        // 根据资费类型提供特定引导
        Map<String, String> typeGuidance = new HashMap<>();
        if (tariffType == null || tariffType == 1) {
            typeGuidance.put("1", "套餐资费：需明确套餐包含的业务内容、有效期、续约规则等");
        }
        if (tariffType == null || tariffType == 2) {
            typeGuidance.put("2", "单项业务资费：需明确计费方式、计费周期、最低消费等");
        }
        if (tariffType == null || tariffType == 3) {
            typeGuidance.put("3", "增值业务资费：需明确业务功能、开通方式、退订规则等");
        }
        guidance.put("typeGuidance", typeGuidance);

        // 价格规范提示
        List<String> priceTips = Arrays.asList(
            "资费标准需明确计价单位",
            "优惠资费不得高于标准资费",
            "需注明资费有效期",
            "涉及折扣的需明确折扣力度和期限"
        );
        guidance.put("priceTips", priceTips);

        // 缓存 30 分钟
        redisTemplate.opsForValue().set(cacheKey, guidance, 30, TimeUnit.MINUTES);

        return guidance;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<TariffFiling> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TariffFiling::getDeleted, 0);
        
        long total = this.count(wrapper);
        stats.put("total", total);
        
        LambdaQueryWrapper<TariffFiling> draftWrapper = new LambdaQueryWrapper<>();
        draftWrapper.eq(TariffFiling::getDeleted, 0).eq(TariffFiling::getFilingStatus, 0);
        stats.put("draftCount", this.count(draftWrapper));
        
        LambdaQueryWrapper<TariffFiling> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(TariffFiling::getDeleted, 0).eq(TariffFiling::getFilingStatus, 1);
        stats.put("pendingCount", this.count(pendingWrapper));
        
        LambdaQueryWrapper<TariffFiling> publishedWrapper = new LambdaQueryWrapper<>();
        publishedWrapper.eq(TariffFiling::getDeleted, 0).eq(TariffFiling::getFilingStatus, 4);
        stats.put("publishedCount", this.count(publishedWrapper));
        
        return stats;
    }

    /**
     * 生成业务编号
     */
    private String generateBusinessCode(Integer tariffType) {
        String prefix = "TF";
        if (tariffType != null) {
            prefix += tariffType;
        }
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", new Random().nextInt(10000));
        return prefix + timestamp + random;
    }
}
