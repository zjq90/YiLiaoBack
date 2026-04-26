package com.yiliao.admin.controller;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.config.JwtTokenUtil;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class SysAdminController {

    @Autowired
    private SysAdminService sysAdminService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        if (username == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }

        SysAdmin admin = sysAdminService.getByUsername(username);
        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        if (!BCrypt.checkpw(password, admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (admin.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        String token = jwtTokenUtil.generateToken(admin.getId(), admin.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("admin", admin);
        return Result.success(result);
    }

    @GetMapping("/page")
    public Result<Page<SysAdmin>> pageList(PageQuery pageQuery,
                                            @RequestParam(required = false) String username,
                                            @RequestParam(required = false) String phone,
                                            @RequestParam(required = false) Integer status) {
        Page<SysAdmin> page = sysAdminService.pageList(pageQuery, username, phone, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<SysAdmin> getById(@PathVariable Long id) {
        SysAdmin admin = sysAdminService.getById(id);
        if (admin != null) {
            admin.setPassword(null);
        }
        return Result.success(admin);
    }

    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody SysAdmin admin) {
        if (!sysAdminService.checkUsernameUnique(admin.getUsername(), null)) {
            return Result.error("用户名已存在");
        }
        admin.setPassword(BCrypt.hashpw(admin.getPassword()));
        admin.setStatus(1);
        boolean success = sysAdminService.save(admin);
        return success ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody SysAdmin admin) {
        if (!sysAdminService.checkUsernameUnique(admin.getUsername(), admin.getId())) {
            return Result.error("用户名已存在");
        }
        SysAdmin existAdmin = sysAdminService.getById(admin.getId());
        if (existAdmin == null) {
            return Result.error("管理员不存在");
        }
        admin.setPassword(null);
        boolean success = sysAdminService.updateById(admin);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = sysAdminService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping("/reset-password/{id}")
    public Result<Boolean> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        boolean success = sysAdminService.resetPassword(id, newPassword);
        return success ? Result.success(true) : Result.error("重置密码失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = sysAdminService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
