package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Customer;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.entity.Withdrawal;
import com.yiliao.admin.mapper.WithdrawalMapper;
import com.yiliao.admin.service.CustomerService;
import com.yiliao.admin.service.SysAdminService;
import com.yiliao.admin.service.WithdrawalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class WithdrawalServiceImpl implements WithdrawalService {

    @Autowired
    private WithdrawalMapper withdrawalMapper;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private SysAdminService sysAdminService;

    @Override
    public Withdrawal getById(Long id) {
        if (id == null) {
            return null;
        }
        return withdrawalMapper.selectById(id);
    }

    @Override
    public List<Withdrawal> getList(String orderNo, Long customerId, Integer status) {
        List<Withdrawal> withdrawals = withdrawalMapper.selectList(
                StringUtils.hasText(orderNo) ? orderNo : null,
                customerId,
                status
        );

        if (withdrawals != null && !withdrawals.isEmpty()) {
            List<Long> customerIds = withdrawals.stream()
                    .map(Withdrawal::getCustomerId)
                    .distinct()
                    .collect(Collectors.toList());

            List<Customer> customers = customerService.getListByIds(customerIds);
            Map<Long, Customer> customerMap = customers.stream()
                    .collect(Collectors.toMap(Customer::getId, c -> c));

            List<Long> adminIds = withdrawals.stream()
                    .filter(w -> w.getAuditAdminId() != null)
                    .map(Withdrawal::getAuditAdminId)
                    .distinct()
                    .collect(Collectors.toList());

            Map<Long, SysAdmin> adminMap = null;
            if (!adminIds.isEmpty()) {
                List<SysAdmin> admins = sysAdminService.getListByIds(adminIds);
                adminMap = admins.stream()
                        .collect(Collectors.toMap(SysAdmin::getId, a -> a));
            }

            final Map<Long, SysAdmin> finalAdminMap = adminMap;
            withdrawals.forEach(w -> {
                Customer customer = customerMap.get(w.getCustomerId());
                if (customer != null) {
                    w.setCustomerPhone(customer.getPhone());
                    w.setCustomerNickname(customer.getNickname());
                }
                if (w.getAuditAdminId() != null && finalAdminMap != null) {
                    SysAdmin admin = finalAdminMap.get(w.getAuditAdminId());
                    if (admin != null) {
                        w.setAuditAdminName(admin.getNickname());
                    }
                }
                w.setStatusName(getStatusName(w.getStatus()));
            });
        }
        return withdrawals;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已通过";
            case 2:
                return "已驳回";
            case 3:
                return "已打款";
            default:
                return "未知状态";
        }
    }

    @Override
    public Withdrawal applyWithdrawal(Long customerId, Withdrawal withdrawal) {
        if (withdrawal.getAmount() == null || withdrawal.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("提现金额必须大于0");
        }

        Customer customer = customerService.getById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (customer.getBalance() == null || customer.getBalance().compareTo(withdrawal.getAmount()) < 0) {
            throw new IllegalArgumentException("余额不足");
        }

        if (!StringUtils.hasText(withdrawal.getBankName())) {
            throw new IllegalArgumentException("请选择银行");
        }
        if (!StringUtils.hasText(withdrawal.getBankAccount())) {
            throw new IllegalArgumentException("请填写银行账号");
        }
        if (!StringUtils.hasText(withdrawal.getAccountName())) {
            throw new IllegalArgumentException("请填写账户姓名");
        }

        BigDecimal newBalance = customer.getBalance().subtract(withdrawal.getAmount());
        customerService.updateBalance(customerId, newBalance);

        withdrawal.setCustomerId(customerId);
        withdrawal.setOrderNo(generateOrderNo());
        withdrawal.setStatus(0);
        withdrawalMapper.insert(withdrawal);

        return withdrawal;
    }

    @Override
    public boolean approve(Long id, Long adminId) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() != null && withdrawal.getStatus() != 0) {
            throw new IllegalArgumentException("该提现记录已处理");
        }

        return withdrawalMapper.updateStatus(id, 1, adminId, LocalDateTime.now(), null) > 0;
    }

    @Override
    public boolean reject(Long id, Long adminId, String rejectReason) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() != null && withdrawal.getStatus() != 0) {
            throw new IllegalArgumentException("该提现记录已处理");
        }

        Customer customer = customerService.getById(withdrawal.getCustomerId());
        if (customer != null) {
            BigDecimal newBalance = customer.getBalance().add(withdrawal.getAmount());
            customerService.updateBalance(withdrawal.getCustomerId(), newBalance);
        }

        return withdrawalMapper.updateStatus(id, 2, adminId, LocalDateTime.now(), rejectReason) > 0;
    }

    @Override
    public boolean confirmPaid(Long id, Long adminId) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() == null || withdrawal.getStatus() != 1) {
            throw new IllegalArgumentException("该提现记录状态不正确，无法确认打款");
        }

        return withdrawalMapper.updateStatus(id, 3, adminId, LocalDateTime.now(), null) > 0;
    }

    @Override
    public String generateOrderNo() {
        String datePrefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.valueOf(System.currentTimeMillis()).substring(7);
        return "TX" + datePrefix + random;
    }
}
