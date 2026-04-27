package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Customer;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CustomerMapper {

    Customer selectById(@Param("id") Long id);

    List<Customer> selectList(@Param("phone") String phone,
                                @Param("nickname") String nickname,
                                @Param("status") Integer status);

    List<Customer> selectListByIds(@Param("ids") List<Long> ids);

    Customer selectByPhone(@Param("phone") String phone);

    int insert(Customer customer);

    int update(Customer customer);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updatePhone(@Param("id") Long id, @Param("phone") String phone);

    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);

    int deleteById(@Param("id") Long id);

    int countByPhone(@Param("phone") String phone, @Param("excludeId") Long excludeId);
}
