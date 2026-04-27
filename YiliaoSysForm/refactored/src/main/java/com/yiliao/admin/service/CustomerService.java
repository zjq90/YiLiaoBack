package com.yiliao.admin.service;

import com.yiliao.admin.entity.Customer;

import java.math.BigDecimal;
import java.util.List;

public interface CustomerService {

    Customer getById(Long id);

    List<Customer> getList(String phone, String nickname, Integer status);

    List<Customer> getListByIds(List<Long> ids);

    Customer register(String phone, String password, String nickname);

    boolean cancelAccount(Long id);

    boolean changePassword(Long id, String oldPassword, String newPassword);

    boolean changePhone(Long id, String oldPhone, String newPhone, String password);

    boolean checkPhoneExists(String phone);

    Customer getByPhone(String phone);

    boolean updateStatus(Long id, Integer status);

    boolean updateBalance(Long id, BigDecimal balance);

    boolean update(Customer customer);
}
