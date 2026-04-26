package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Customer;

public interface CustomerService extends IService<Customer> {

    Page<Customer> pageList(PageQuery pageQuery, String phone, String nickname, Integer status);

    Customer register(String phone, String password, String nickname);

    boolean cancelAccount(Long id);

    boolean changePassword(Long id, String oldPassword, String newPassword);

    boolean changePhone(Long id, String oldPhone, String newPhone, String password);

    boolean checkPhoneExists(String phone);

    Customer getByPhone(String phone);

    boolean updateStatus(Long id, Integer status);
}
