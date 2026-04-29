package com.yiliao.admin.service;

import com.yiliao.admin.entity.Orders;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface OrderService {

    Orders getById(Long id);

    Orders getByIdWithItems(Long id);

    List<Orders> getList(String orderNo, Long customerId, Long supplierId, Integer status, Integer orderType, LocalDate startDate, LocalDate endDate);

    Map<String, Object> getOverview(LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> getTrend(LocalDate startDate, LocalDate endDate, String type);

    boolean updateStatus(Long id, Integer status, String remark);

    boolean delivery(Long id, String logisticsCompany, String logisticsNo);

    boolean cancel(Long id, String reason);
}
