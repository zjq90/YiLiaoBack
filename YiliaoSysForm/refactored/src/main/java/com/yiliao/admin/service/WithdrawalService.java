package com.yiliao.admin.service;

import com.yiliao.admin.entity.Withdrawal;

import java.util.List;

public interface WithdrawalService {

    Withdrawal getById(Long id);

    List<Withdrawal> getList(String orderNo, Long customerId, Integer status);

    Withdrawal applyWithdrawal(Long customerId, Withdrawal withdrawal);

    boolean approve(Long id, Long adminId);

    boolean reject(Long id, Long adminId, String rejectReason);

    boolean confirmPaid(Long id, Long adminId);

    String generateOrderNo();
}
