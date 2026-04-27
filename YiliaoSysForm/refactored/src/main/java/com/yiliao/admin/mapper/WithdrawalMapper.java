package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Withdrawal;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WithdrawalMapper {

    Withdrawal selectById(@Param("id") Long id);

    List<Withdrawal> selectList(@Param("orderNo") String orderNo,
                                  @Param("customerId") Long customerId,
                                  @Param("status") Integer status);

    int insert(Withdrawal withdrawal);

    int update(Withdrawal withdrawal);

    int updateStatus(@Param("id") Long id,
                      @Param("status") Integer status,
                      @Param("auditAdminId") Long auditAdminId,
                      @Param("auditTime") LocalDateTime auditTime,
                      @Param("rejectReason") String rejectReason);

    int deleteById(@Param("id") Long id);
}
