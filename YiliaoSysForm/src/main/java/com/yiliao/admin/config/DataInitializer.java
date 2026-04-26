package com.yiliao.admin.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysAdminService sysAdminService;

    @Override
    public void run(String... args) throws Exception {
        initAdmin();
    }

    private void initAdmin() {
        SysAdmin existAdmin = sysAdminService.getOne(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, "admin"));
        
        if (existAdmin == null) {
            SysAdmin admin = new SysAdmin();
            admin.setUsername("admin");
            admin.setPassword(BCrypt.hashpw("123456"));
            admin.setNickname("超级管理员");
            admin.setPhone("13800138000");
            admin.setEmail("admin@yiliao.com");
            admin.setStatus(1);
            sysAdminService.save(admin);
            System.out.println("========================================");
            System.out.println("默认管理员已创建:");
            System.out.println("用户名: admin");
            System.out.println("密码: 123456");
            System.out.println("========================================");
        } else {
            System.out.println("管理员账户已存在，检查密码...");
            boolean matches = BCrypt.checkpw("123456", existAdmin.getPassword());
            if (!matches) {
                System.out.println("密码不匹配，正在重置为 123456...");
                existAdmin.setPassword(BCrypt.hashpw("123456"));
                sysAdminService.updateById(existAdmin);
                System.out.println("密码已重置！");
            }
            System.out.println("========================================");
            System.out.println("登录信息:");
            System.out.println("用户名: admin");
            System.out.println("密码: 123456");
            System.out.println("========================================");
        }
    }
}
