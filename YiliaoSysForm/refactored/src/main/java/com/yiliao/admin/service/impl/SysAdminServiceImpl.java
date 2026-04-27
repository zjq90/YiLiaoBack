package com.yiliao.admin.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.mapper.SysAdminMapper;
import com.yiliao.admin.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class SysAdminServiceImpl implements SysAdminService {

    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Override
    public SysAdmin getById(Long id) {
        if (id == null) {
            return null;
        }
        return sysAdminMapper.selectById(id);
    }

    @Override
    public SysAdmin getByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return null;
        }
        return sysAdminMapper.selectByUsername(username);
    }

    @Override
    public List<SysAdmin> getList(String username, String phone, Integer status) {
        return sysAdminMapper.selectList(
                StringUtils.hasText(username) ? username : null,
                StringUtils.hasText(phone) ? phone : null,
                status
        );
    }

    @Override
    public List<SysAdmin> getListByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return sysAdminMapper.selectListByIds(ids);
    }

    @Override
    public boolean save(SysAdmin sysAdmin) {
        if (sysAdmin == null) {
            return false;
        }
        if (!StringUtils.hasText(sysAdmin.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (!StringUtils.hasText(sysAdmin.getPassword())) {
            throw new IllegalArgumentException("密码不能为空");
        }
        sysAdmin.setPassword(BCrypt.hashpw(sysAdmin.getPassword()));
        if (sysAdmin.getStatus() == null) {
            sysAdmin.setStatus(1);
        }
        return sysAdminMapper.insert(sysAdmin) > 0;
    }

    @Override
    public boolean update(SysAdmin sysAdmin) {
        if (sysAdmin == null || sysAdmin.getId() == null) {
            return false;
        }
        return sysAdminMapper.update(sysAdmin) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return sysAdminMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean resetPassword(Long id, String newPassword) {
        if (id == null || !StringUtils.hasText(newPassword)) {
            return false;
        }
        String encodedPassword = BCrypt.hashpw(newPassword);
        return sysAdminMapper.updatePassword(id, encodedPassword) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        return sysAdminMapper.deleteById(id) > 0;
    }

    @Override
    public boolean checkUsernameUnique(String username, Long excludeId) {
        if (!StringUtils.hasText(username)) {
            return false;
        }
        int count = sysAdminMapper.countByUsername(username, excludeId);
        return count == 0;
    }

    @Override
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        if (!StringUtils.hasText(rawPassword) || !StringUtils.hasText(encodedPassword)) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, encodedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String encodePassword(String rawPassword) {
        if (!StringUtils.hasText(rawPassword)) {
            return null;
        }
        return BCrypt.hashpw(rawPassword);
    }
}