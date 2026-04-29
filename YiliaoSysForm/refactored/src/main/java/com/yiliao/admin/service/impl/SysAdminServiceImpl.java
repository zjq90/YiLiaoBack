package com.yiliao.admin.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.yiliao.admin.common.PageResult;
import com.yiliao.admin.entity.SysAdmin;
import com.yiliao.admin.mapper.SysAdminMapper;
import com.yiliao.admin.service.SysAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SysAdminServiceImpl implements SysAdminService {

    private static final Logger log = LoggerFactory.getLogger(SysAdminServiceImpl.class);

    @Autowired
    private SysAdminMapper sysAdminMapper;

    @PostConstruct
    public void initDefaultAdmin() {
        try {
            SysAdmin existing = sysAdminMapper.selectByUsername("admin");
            if (existing == null) {
                SysAdmin admin = new SysAdmin();
                admin.setUsername("admin");
                admin.setPassword(BCrypt.hashpw("123456"));
                admin.setNickname("系统管理员");
                admin.setStatus(1);
                admin.setDeleted(0);
                sysAdminMapper.insert(admin);
                log.info("默认管理员账号已创建: admin / 123456");
            } else {
                String correctPassword = BCrypt.hashpw("123456");
                if (!correctPassword.equals(existing.getPassword())) {
                    sysAdminMapper.updatePassword(existing.getId(), correctPassword);
                    log.info("管理员密码已重置: admin / 123456");
                }
            }
        } catch (Exception e) {
            log.warn("初始化默认管理员失败: {}", e.getMessage());
        }
    }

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
    public PageResult<SysAdmin> getPageList(String username, String phone, Integer status, Long current, Long size) {
        long offset = (current - 1) * size;
        List<SysAdmin> records = sysAdminMapper.selectPageList(
                StringUtils.hasText(username) ? username : null,
                StringUtils.hasText(phone) ? phone : null,
                status,
                offset,
                size
        );
        long total = sysAdminMapper.count(
                StringUtils.hasText(username) ? username : null,
                StringUtils.hasText(phone) ? phone : null,
                status
        );
        return new PageResult<>(records, total, current, size);
    }

    @Override
    public List<SysAdmin> getListByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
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