package com.yiliao.admin.controller;

import com.alibaba.fastjson.JSON;
import com.yiliao.admin.common.PageResult;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.service.SysAdminService;
import com.yiliao.admin.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class SysAdminController {

    @Autowired
    private SysAdminService sysAdminService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @GetMapping("/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }

        SysAdmin admin = sysAdminService.getByUsername(username);
        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        if (!sysAdminService.checkPassword(password, admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        String token = jwtTokenUtil.generateToken(admin.getId(), admin.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        admin.setPassword(null);
        result.put("admin", admin);

        return Result.success(result);
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<PageResult<SysAdmin>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        PageResult<SysAdmin> pageResult = sysAdminService.getPageList(username, phone, status, current, size);
        if (pageResult.getRecords() != null) {
            pageResult.getRecords().forEach(admin -> admin.setPassword(null));
        }
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<SysAdmin> getById(@PathVariable Long id) {
        SysAdmin admin = sysAdminService.getById(id);
        if (admin != null) {
            admin.setPassword(null);
        }
        return Result.success(admin);
    }

    @PostMapping
    @ResponseBody
    public Result<Boolean> add(@RequestBody SysAdmin admin) {
        if (admin.getUsername() == null || admin.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (admin.getPassword() == null || admin.getPassword().isEmpty()) {
            return Result.error("密码不能为空");
        }

        if (!sysAdminService.checkUsernameUnique(admin.getUsername(), null)) {
            return Result.error("用户名已存在");
        }

        boolean success = sysAdminService.save(admin);
        return success ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody SysAdmin admin) {
        if (admin.getId() == null) {
            return Result.error("管理员ID不能为空");
        }

        SysAdmin existAdmin = sysAdminService.getById(admin.getId());
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }

        if (admin.getUsername() != null && !admin.getUsername().equals(existAdmin.getUsername())) {
            if (!sysAdminService.checkUsernameUnique(admin.getUsername(), admin.getId())) {
                return Result.error("用户名已存在");
            }
        }

        admin.setPassword(null);
        boolean success = sysAdminService.update(admin);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = sysAdminService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping("/reset-password/{id}")
    @ResponseBody
    public Result<Boolean> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        boolean success = sysAdminService.resetPassword(id, newPassword);
        return success ? Result.success(true) : Result.error("重置密码失败");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = sysAdminService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}