package com.yiliao.admin.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.mapper.SysAdminMapper;
import com.yiliao.admin.service.SysAdminService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Service
public class SysAdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements SysAdminService {

    @Override
    public Page<SysAdmin> pageList(PageQuery pageQuery, String username, String phone, Integer status) {
        Page<SysAdmin> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysAdmin::getUsername, username);
        }
        if (StringUtils.hasText(phone)) {
            wrapper.like(SysAdmin::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(SysAdmin::getStatus, status);
        }
        wrapper.orderByDesc(SysAdmin::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        SysAdmin admin = new SysAdmin();
        admin.setId(id);
        admin.setStatus(status);
        return this.updateById(admin);
    }

    @Override
    public SysAdmin getByUsername(String username) {
        return this.lambdaQuery()
                .eq(SysAdmin::getUsername, username)
                .one();
    }

    @Override
    public boolean resetPassword(Long id, String newPassword) {
        SysAdmin admin = new SysAdmin();
        admin.setId(id);
        admin.setPassword(BCrypt.hashpw(newPassword));
        return this.updateById(admin);
    }

    @Override
    public boolean checkUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAdmin::getUsername, username);
        if (excludeId != null) {
            wrapper.ne(SysAdmin::getId, excludeId);
        }
        return this.count(wrapper) == 0;
    }
}
