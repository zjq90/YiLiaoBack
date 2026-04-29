package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Orders;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface OrderMapper {

    Orders selectById(@Param("id") Long id);

    List<Orders> selectList(@Param("orderNo") String orderNo,
                              @Param("customerId") Long customerId,
                              @Param("supplierId") Long supplierId,
                              @Param("status") Integer status,
                              @Param("orderType") Integer orderType,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    Map<String, Object> selectOverview(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<Map<String, Object>> selectDailyTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateDelivery(@Param("id") Long id);

    int updateCancel(@Param("id") Long id);
}
