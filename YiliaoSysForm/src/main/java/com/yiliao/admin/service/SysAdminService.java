package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.SysAdmin;

public interface SysAdminService extends IService<SysAdmin> {

    Page<SysAdmin> pageList(PageQuery pageQuery, String username, String phone, Integer status);

    boolean updateStatus(Long id, Integer status);

    SysAdmin getByUsername(String username);

    boolean resetPassword(Long id, String newPassword);

    boolean checkUsernameUnique(String username, Long excludeId);
}
