package com.yiliao.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.common.SecurityUtils;
import com.yiliao.admin.entity.Withdrawal;
import com.yiliao.admin.service.WithdrawalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/withdrawal")
public class WithdrawalController {

    @Autowired
    private WithdrawalService withdrawalService;

    @GetMapping("/page")
    public Result<Page<Withdrawal>> pageList(PageQuery pageQuery,
                                               @RequestParam(required = false) String orderNo,
                                               @RequestParam(required = false) Long customerId,
                                               @RequestParam(required = false) Integer status) {
        Page<Withdrawal> page = withdrawalService.pageList(pageQuery, orderNo, customerId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Withdrawal> getById(@PathVariable Long id) {
        Withdrawal withdrawal = withdrawalService.getById(id);
        return Result.success(withdrawal);
    }

    @PostMapping("/apply")
    public Result<Withdrawal> applyWithdrawal(@RequestBody Withdrawal withdrawal) {
        Long customerId = SecurityUtils.getCurrentUserId();
        
        if (withdrawal.getCustomerId() == null) {
            withdrawal.setCustomerId(customerId);
        } else if (!withdrawal.getCustomerId().equals(customerId)) {
            return Result.error("只能申请自己的提现");
        }

        try {
            Withdrawal result = withdrawalService.applyWithdrawal(customerId, withdrawal);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        Long adminId = SecurityUtils.getCurrentUserId();

        try {
            boolean success = withdrawalService.approve(id, adminId);
            return success ? Result.success(true) : Result.error("审核通过失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id,
                                    @RequestBody Map<String, String> form) {
        Long adminId = SecurityUtils.getCurrentUserId();

        String rejectReason = form.get("rejectReason");
        if (!StringUtils.hasText(rejectReason)) {
            return Result.error("请填写驳回原因");
        }

        try {
            boolean success = withdrawalService.reject(id, adminId, rejectReason);
            return success ? Result.success(true) : Result.error("驳回失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/confirm-paid/{id}")
    public Result<Boolean> confirmPaid(@PathVariable Long id) {
        Long adminId = SecurityUtils.getCurrentUserId();

        try {
            boolean success = withdrawalService.confirmPaid(id, adminId);
            return success ? Result.success(true) : Result.error("确认打款失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<Page<Withdrawal>> getMyWithdrawals(PageQuery pageQuery,
                                                        @RequestParam(required = false) Integer status) {
        Long customerId = SecurityUtils.getCurrentUserId();

        Page<Withdrawal> page = withdrawalService.pageList(pageQuery, null, customerId, status);
        return Result.success(page);
    }
}
