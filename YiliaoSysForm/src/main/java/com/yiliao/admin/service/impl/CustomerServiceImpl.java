package com.yiliao.admin.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Customer;
import com.yiliao.admin.mapper.CustomerMapper;
import com.yiliao.admin.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    @Override
    public Page<Customer> pageList(PageQuery pageQuery, String phone, String nickname, Integer status) {
        Page<Customer> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(phone)) {
            wrapper.like(Customer::getPhone, phone);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(Customer::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(Customer::getStatus, status);
        }
        wrapper.orderByDesc(Customer::getCreateTime);
        return this.page(page, wrapper);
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
        customer.setPassword(BCrypt.hashpw(password));
        customer.setNickname(StringUtils.hasText(nickname) ? nickname : "用户" + phone.substring(phone.length() - 4));
        customer.setGender(0);
        customer.setBalance(BigDecimal.ZERO);
        customer.setStatus(1);
        this.save(customer);
        return customer;
    }

    @Override
    public boolean cancelAccount(Long id) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (customer.getStatus() == 2) {
            throw new IllegalArgumentException("该账号已注销");
        }
        if (customer.getBalance() != null && customer.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("请先提现账户余额");
        }

        Customer updateCustomer = new Customer();
        updateCustomer.setId(id);
        updateCustomer.setStatus(2);
        updateCustomer.setNickname("已注销用户");
        return this.updateById(updateCustomer);
    }

    @Override
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        Customer customer = this.getById(id);
        if (customer == null) {
            throw new IllegalArgumentException("客户不存在");
        }
        if (!BCrypt.checkpw(oldPassword, customer.getPassword())) {
            throw new IllegalArgumentException("原密码错误");
        }

        Customer updateCustomer = new Customer();
        updateCustomer.setId(id);
        updateCustomer.setPassword(BCrypt.hashpw(newPassword));
        return this.updateById(updateCustomer);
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
        if (!BCrypt.checkpw(password, customer.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        if (checkPhoneExists(newPhone)) {
            throw new IllegalArgumentException("新手机号已被注册");
        }

        Customer updateCustomer = new Customer();
        updateCustomer.setId(id);
        updateCustomer.setPhone(newPhone);
        return this.updateById(updateCustomer);
    }

    @Override
    public boolean checkPhoneExists(String phone) {
        return this.lambdaQuery()
                .eq(Customer::getPhone, phone)
                .count() > 0;
    }

    @Override
    public Customer getByPhone(String phone) {
        return this.lambdaQuery()
                .eq(Customer::getPhone, phone)
                .one();
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setStatus(status);
        return this.updateById(customer);
    }
}
