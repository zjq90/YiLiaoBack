package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Withdrawal;

public interface WithdrawalService extends IService<Withdrawal> {

    Page<Withdrawal> pageList(PageQuery pageQuery, String orderNo, Long customerId, Integer status);

    Withdrawal applyWithdrawal(Long customerId, Withdrawal withdrawal);

    boolean approve(Long id, Long adminId);

    boolean reject(Long id, Long adminId, String rejectReason);

    boolean confirmPaid(Long id, Long adminId);

    String generateOrderNo();
}
