package com.yiliao.admin.service;

import com.yiliao.admin.entity.SysAdmin;

import java.util.List;

public interface SysAdminService {

    SysAdmin getById(Long id);

    SysAdmin getByUsername(String username);

    List<SysAdmin> getList(String username, String phone, Integer status);

    List<SysAdmin> getListByIds(List<Long> ids);

    boolean save(SysAdmin sysAdmin);

    boolean update(SysAdmin sysAdmin);

    boolean updateStatus(Long id, Integer status);

    boolean resetPassword(Long id, String newPassword);

    boolean removeById(Long id);

    boolean checkUsernameUnique(String username, Long excludeId);

    boolean checkPassword(String rawPassword, String encodedPassword);

    String encodePassword(String rawPassword);
}