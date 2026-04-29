package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Withdrawal;
import com.yiliao.admin.service.WithdrawalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/withdrawal")
public class WithdrawalController {

    @Autowired
    private WithdrawalService withdrawalService;

    @GetMapping("/list")
    public Result<List<Withdrawal>> list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Integer status) {
        List<Withdrawal> list = withdrawalService.getList(orderNo, customerId, status);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Withdrawal> getById(@PathVariable Long id) {
        Withdrawal withdrawal = withdrawalService.getById(id);
        return Result.success(withdrawal);
    }

    @PostMapping("/apply")
    public Result<Withdrawal> apply(@RequestBody Map<String, Object> form) {
        Long customerId = ((Number) form.get("customerId")).longValue();
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setAmount(new java.math.BigDecimal(form.get("amount").toString()));
        withdrawal.setBankName((String) form.get("bankName"));
        withdrawal.setBankAccount((String) form.get("bankAccount"));
        withdrawal.setAccountName((String) form.get("accountName"));
        
        Withdrawal result = withdrawalService.applyWithdrawal(customerId, withdrawal);
        return Result.success(result);
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        Long adminId = 1L;
        boolean success = withdrawalService.approve(id, adminId);
        return success ? Result.success(true) : Result.error("审核失败");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id, @RequestBody Map<String, String> form) {
        String reason = form.get("reason");
        Long adminId = 1L;
        boolean success = withdrawalService.reject(id, adminId, reason);
        return success ? Result.success(true) : Result.error("审核失败");
    }

    @PutMapping("/confirm/{id}")
    public Result<Boolean> confirmPaid(@PathVariable Long id) {
        Long adminId = 1L;
        boolean success = withdrawalService.confirmPaid(id, adminId);
        return success ? Result.success(true) : Result.error("确认失败");
    }
}
