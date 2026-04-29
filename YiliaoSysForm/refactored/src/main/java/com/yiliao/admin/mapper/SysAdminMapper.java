package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.SysAdmin;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SysAdminMapper {

    SysAdmin selectById(@Param("id") Long id);

    SysAdmin selectByUsername(@Param("username") String username);

    List<SysAdmin> selectList(@Param("username") String username,
                                @Param("phone") String phone,
                                @Param("status") Integer status);

    List<SysAdmin> selectPageList(@Param("username") String username,
                                   @Param("phone") String phone,
                                   @Param("status") Integer status,
                                   @Param("offset") Long offset,
                                   @Param("limit") Long limit);

    long count(@Param("username") String username,
               @Param("phone") String phone,
               @Param("status") Integer status);

    List<SysAdmin> selectListByIds(@Param("ids") List<Long> ids);

    int insert(SysAdmin sysAdmin);

    int update(SysAdmin sysAdmin);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int deleteById(@Param("id") Long id);

    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);
}