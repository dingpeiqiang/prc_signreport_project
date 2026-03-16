package com.prc.signreport.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.prc.signreport.entity.TariffFiling;
import com.prc.signreport.model.Message;
import com.prc.signreport.model.MessageType;
import com.prc.signreport.model.ValidationResult;
import com.prc.signreport.service.TariffFilingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资费备案控制器
 * Tariff Filing Controller
 */
@RestController
@RequestMapping("/api/filing")
@CrossOrigin(origins = "*")
public class FilingController {

    @Autowired
    private TariffFilingService filingService;

    /**
     * 查询备案详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        TariffFiling filing = filingService.getById(id);
        if (filing != null) {
            result.put("success", true);
            result.put("data", filing);
        } else {
            result.put("success", false);
            result.put("message", "备案不存在");
        }
        return result;
    }

    /**
     * 分页查询备案列表
     */
    @GetMapping("/page")
    public Map<String, Object> pageList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            TariffFiling query) {
        Map<String, Object> result = new HashMap<>();
        Page<TariffFiling> page = filingService.pageList(pageNum, pageSize, query);
        result.put("success", true);
        result.put("data", page);
        return result;
    }

    /**
     * 保存备案
     */
    @PostMapping
    public Map<String, Object> save(@RequestBody TariffFiling filing) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.save(filing);
            result.put("success", success);
            if (success) {
                result.put("message", "保存成功");
                result.put("data", filing);
            } else {
                result.put("message", "保存失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新备案
     */
    @PutMapping
    public Map<String, Object> update(@RequestBody TariffFiling filing) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.update(filing);
            result.put("success", success);
            if (success) {
                result.put("message", "更新成功");
            } else {
                result.put("message", "更新失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除备案
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.delete(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除成功");
            } else {
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 提交审核
     */
    @PostMapping("/{id}/submit")
    public Map<String, Object> submitForAudit(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.submitForAudit(id);
            result.put("success", success);
            if (success) {
                result.put("message", "提交审核成功");
            } else {
                result.put("message", "提交审核失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "提交审核失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 审核通过
     */
    @PostMapping("/{id}/audit/pass")
    public Map<String, Object> auditPass(
            @PathVariable Long id,
            @RequestParam(required = false) String comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.auditPass(id, comment);
            result.put("success", success);
            if (success) {
                result.put("message", "审核通过");
            } else {
                result.put("message", "审核通过失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核通过失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 审核拒绝
     */
    @PostMapping("/{id}/audit/reject")
    public Map<String, Object> auditReject(
            @PathVariable Long id,
            @RequestParam String comment) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.auditReject(id, comment);
            result.put("success", success);
            if (success) {
                result.put("message", "审核拒绝");
            } else {
                result.put("message", "审核拒绝失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核拒绝失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 发布备案
     */
    @PostMapping("/{id}/publish")
    public Map<String, Object> publish(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = filingService.publish(id);
            result.put("success", success);
            if (success) {
                result.put("message", "发布成功");
            } else {
                result.put("message", "发布失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "发布失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 实时校验
     */
    @PostMapping("/validate/realtime")
    public Map<String, Object> validateRealTime(@RequestBody TariffFiling filing) {
        Map<String, Object> result = new HashMap<>();
        ValidationResult validation = filingService.validateRealTime(filing);
        result.put("success", true);
        result.put("data", validation);
        return result;
    }

    /**
     * 批量校验
     */
    @PostMapping("/validate/batch")
    public Map<String, Object> validateBatch(@RequestBody List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        Map<Long, ValidationResult> validations = filingService.validateBatch(ids);
        result.put("success", true);
        result.put("data", validations);
        return result;
    }

    /**
     * 智能推荐
     */
    @GetMapping("/recommend")
    public Map<String, Object> getRecommendations(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        List<TariffFiling> recommendations = filingService.getRecommendations(keyword);
        result.put("success", true);
        result.put("data", recommendations);
        return result;
    }

    /**
     * 获取填写引导
     */
    @GetMapping("/guidance")
    public Map<String, Object> getFilingGuidance(@RequestParam(required = false) Integer tariffType) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> guidance = filingService.getFilingGuidance(tariffType);
        result.put("success", true);
        result.put("data", guidance);
        return result;
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> stats = filingService.getStatistics();
        result.put("success", true);
        result.put("data", stats);
        return result;
    }
}
