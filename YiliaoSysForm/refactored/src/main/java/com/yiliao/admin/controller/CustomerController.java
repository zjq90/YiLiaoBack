package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Customer;
import com.yiliao.admin.service.CustomerService;
import com.yiliao.admin.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<Customer>> list(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer status) {
        List<Customer> list = customerService.getList(
                StringUtils.hasText(phone) ? phone : null,
                StringUtils.hasText(nickname) ? nickname : null,
                status
        );
        if (list != null) {
            list.forEach(c -> c.setPassword(null));
        }
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<Customer> getById(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer != null) {
            customer.setPassword(null);
        }
        return Result.success(customer);
    }

    @PostMapping("/register")
    @ResponseBody
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> registerForm) {
        String phone = registerForm.get("phone");
        String password = registerForm.get("password");
        String nickname = registerForm.get("nickname");

        if (!StringUtils.hasText(phone)) {
            return Result.error("手机号不能为空");
        }
        if (!StringUtils.hasText(password)) {
            return Result.error("密码不能为空");
        }

        try {
            Customer customer = customerService.register(phone, password, nickname);
            String token = jwtTokenUtil.generateToken(customer.getId(), customer.getPhone());
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            customer.setPassword(null);
            result.put("customer", customer);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String phone = loginForm.get("phone");
        String password = loginForm.get("password");

        if (!StringUtils.hasText(phone) || !StringUtils.hasText(password)) {
            return Result.error("手机号或密码不能为空");
        }

        Customer customer = customerService.getByPhone(phone);
        if (customer == null) {
            return Result.error("手机号或密码错误");
        }

        if (!password.equals(customer.getPassword())) {
            return Result.error("手机号或密码错误");
        }

        if (customer.getStatus() != null && customer.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        if (customer.getStatus() != null && customer.getStatus() == 2) {
            return Result.error("账号已注销");
        }

        String token = jwtTokenUtil.generateToken(customer.getId(), customer.getPhone());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        customer.setPassword(null);
        result.put("customer", customer);
        return Result.success(result);
    }

    @PutMapping("/cancel/{id}")
    @ResponseBody
    public Result<Boolean> cancelAccount(@PathVariable Long id) {
        try {
            boolean success = customerService.cancelAccount(id);
            return success ? Result.success(true) : Result.error("注销失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/change-password/{id}")
    @ResponseBody
    public Result<Boolean> changePassword(@PathVariable Long id,
                                            @RequestBody Map<String, String> form) {
        String oldPassword = form.get("oldPassword");
        String newPassword = form.get("newPassword");

        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.error("请输入原密码和新密码");
        }

        try {
            boolean success = customerService.changePassword(id, oldPassword, newPassword);
            return success ? Result.success(true) : Result.error("修改密码失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/change-phone/{id}")
    @ResponseBody
    public Result<Boolean> changePhone(@PathVariable Long id,
                                         @RequestBody Map<String, String> form) {
        String oldPhone = form.get("oldPhone");
        String newPhone = form.get("newPhone");
        String password = form.get("password");

        if (!StringUtils.hasText(oldPhone) || !StringUtils.hasText(newPhone) || !StringUtils.hasText(password)) {
            return Result.error("请填写完整信息");
        }

        try {
            boolean success = customerService.changePhone(id, oldPhone, newPhone, password);
            return success ? Result.success(true) : Result.error("修改手机号失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = customerService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody Customer customer) {
        Customer existCustomer = customerService.getById(customer.getId());
        if (existCustomer == null) {
            return Result.error("客户不存在");
        }
        customer.setPhone(null);
        customer.setPassword(null);
        customer.setBalance(null);
        boolean success = customerService.update(customer);
        return success ? Result.success(true) : Result.error("更新失败");
    }
}
