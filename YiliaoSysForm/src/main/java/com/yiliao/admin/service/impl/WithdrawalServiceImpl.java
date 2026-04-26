package com.yiliao.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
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
public class WithdrawalServiceImpl extends ServiceImpl<WithdrawalMapper, Withdrawal> implements WithdrawalService {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private SysAdminService sysAdminService;

    @Override
    public Page<Withdrawal> pageList(PageQuery pageQuery, String orderNo, Long customerId, Integer status) {
        Page<Withdrawal> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Withdrawal> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(orderNo)) {
            wrapper.like(Withdrawal::getOrderNo, orderNo);
        }
        if (customerId != null) {
            wrapper.eq(Withdrawal::getCustomerId, customerId);
        }
        if (status != null) {
            wrapper.eq(Withdrawal::getStatus, status);
        }
        wrapper.orderByDesc(Withdrawal::getCreateTime);
        Page<Withdrawal> resultPage = this.page(page, wrapper);

        if (CollUtil.isNotEmpty(resultPage.getRecords())) {
            List<Long> customerIds = resultPage.getRecords().stream()
                    .map(Withdrawal::getCustomerId)
                    .distinct()
                    .collect(Collectors.toList());
            List<Customer> customers = customerService.listByIds(customerIds);
            Map<Long, Customer> customerMap = customers.stream()
                    .collect(Collectors.toMap(Customer::getId, c -> c));

            List<Long> adminIds = resultPage.getRecords().stream()
                    .filter(w -> w.getAuditAdminId() != null)
                    .map(Withdrawal::getAuditAdminId)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, SysAdmin> adminMap = null;
            if (CollUtil.isNotEmpty(adminIds)) {
                List<SysAdmin> admins = sysAdminService.listByIds(adminIds);
                adminMap = admins.stream()
                        .collect(Collectors.toMap(SysAdmin::getId, a -> a));
            }

            final Map<Long, SysAdmin> finalAdminMap = adminMap;
            resultPage.getRecords().forEach(w -> {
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
        return resultPage;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已驳回";
            case 3: return "已打款";
            default: return "未知状态";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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

        customer.setBalance(customer.getBalance().subtract(withdrawal.getAmount()));
        customerService.updateById(customer);

        withdrawal.setCustomerId(customerId);
        withdrawal.setOrderNo(generateOrderNo());
        withdrawal.setStatus(0);
        this.save(withdrawal);

        return withdrawal;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approve(Long id, Long adminId) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() != 0) {
            throw new IllegalArgumentException("该提现记录已处理");
        }

        withdrawal.setStatus(1);
        withdrawal.setAuditTime(LocalDateTime.now());
        withdrawal.setAuditAdminId(adminId);
        return this.updateById(withdrawal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reject(Long id, Long adminId, String rejectReason) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() != 0) {
            throw new IllegalArgumentException("该提现记录已处理");
        }

        Customer customer = customerService.getById(withdrawal.getCustomerId());
        if (customer != null) {
            customer.setBalance(customer.getBalance().add(withdrawal.getAmount()));
            customerService.updateById(customer);
        }

        withdrawal.setStatus(2);
        withdrawal.setRejectReason(rejectReason);
        withdrawal.setAuditTime(LocalDateTime.now());
        withdrawal.setAuditAdminId(adminId);
        return this.updateById(withdrawal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmPaid(Long id, Long adminId) {
        Withdrawal withdrawal = this.getById(id);
        if (withdrawal == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        if (withdrawal.getStatus() != 1) {
            throw new IllegalArgumentException("该提现记录状态不正确，无法确认打款");
        }

        withdrawal.setStatus(3);
        withdrawal.setAuditAdminId(adminId);
        return this.updateById(withdrawal);
    }

    @Override
    public String generateOrderNo() {
        String datePrefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = IdUtil.getSnowflake(1, 1).nextIdStr().substring(0, 10);
        return "TX" + datePrefix + random;
    }
}
