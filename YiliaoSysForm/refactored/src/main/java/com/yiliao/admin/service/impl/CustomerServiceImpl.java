package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Customer;
import com.yiliao.admin.mapper.CustomerMapper;
import com.yiliao.admin.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public Customer getById(Long id) {
        if (id == null) {
            return null;
        }
        return customerMapper.selectById(id);
    }

    @Override
    public List<Customer> getList(String phone, String nickname, Integer status) {
        return customerMapper.selectList(
                StringUtils.hasText(phone) ? phone : null,
                StringUtils.hasText(nickname) ? nickname : null,
                status
        );
    }

    @Override
    public List<Customer> getListByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return customerMapper.selectListByIds(ids);
    }

    @Override
    public Customer register(String phone, String password, String nickname) {
        if (!StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (!StringUtils.hasText(password)) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (checkPhoneExists(phone)) {
            throw new IllegalArgumentException("该手机号已被注册");
        }

        Customer customer = new Customer();
        customer.setPhone(phone);
        customer.setPassword(password);
        customer.setNickname(StringUtils.hasText(nickname) ? nickname : "用户" + phone.substring(phone.length() - 4));
        customer.setGender(0);
        customer.setBalance(BigDecimal.ZERO);
        customer.setStatus(1);
        customerMapper.insert(customer);
        return customer;
    }

    @Override
    public boolean cancelAccount(Long id) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (customer.getStatus() != null && customer.getStatus() == 2) {
            throw new IllegalArgumentException("该账号已注销");
        }
        if (customer.getBalance() != null && customer.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("请先提现账户余额");
        }

        Customer updateCustomer = new Customer();
        updateCustomer.setId(id);
        updateCustomer.setStatus(2);
        updateCustomer.setNickname("已注销用户");
        return customerMapper.update(updateCustomer) > 0;
    }

    @Override
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (!oldPassword.equals(customer.getPassword())) {
            throw new IllegalArgumentException("原密码错误");
        }

        return customerMapper.updatePassword(id, newPassword) > 0;
    }

    @Override
    public boolean changePhone(Long id, String oldPhone, String newPhone, String password) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (!customer.getPhone().equals(oldPhone)) {
            throw new IllegalArgumentException("原手机号不正确");
        }
        if (!password.equals(customer.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        if (checkPhoneExists(newPhone)) {
            throw new IllegalArgumentException("新手机号已被注册");
        }

        return customerMapper.updatePhone(id, newPhone) > 0;
    }

    @Override
    public boolean checkPhoneExists(String phone) {
        if (!StringUtils.hasText(phone)) {
            return false;
        }
        return customerMapper.countByPhone(phone, null) > 0;
    }

    @Override
    public Customer getByPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return null;
        }
        return customerMapper.selectByPhone(phone);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return customerMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean updateBalance(Long id, BigDecimal balance) {
        if (id == null || balance == null) {
            return false;
        }
        return customerMapper.updateBalance(id, balance) > 0;
    }

    @Override
    public boolean update(Customer customer) {
        if (customer == null || customer.getId() == null) {
            return false;
        }
        return customerMapper.update(customer) > 0;
    }
}
