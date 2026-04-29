package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Orders;
import com.yiliao.admin.mapper.OrderMapper;
import com.yiliao.admin.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Orders getById(Long id) {
        if (id == null) {
            return null;
        }
        return orderMapper.selectById(id);
    }

    @Override
    public Orders getByIdWithItems(Long id) {
        if (id == null) {
            return null;
        }
        Orders order = orderMapper.selectById(id);
        if (order != null) {
            order.setOrderItems(new ArrayList<>());
        }
        return order;
    }

    @Override
    public List<Orders> getList(String orderNo, Long customerId, Long supplierId, Integer status, Integer orderType, LocalDate startDate, LocalDate endDate) {
        return orderMapper.selectList(
                StringUtils.hasText(orderNo) ? orderNo : null,
                customerId,
                supplierId,
                status,
                orderType,
                startDate,
                endDate
        );
    }

    @Override
    public Map<String, Object> getOverview(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = orderMapper.selectOverview(startDate, endDate);
        if (result == null) {
            result = new HashMap<>();
            result.put("totalOrders", 0);
            result.put("totalAmount", 0);
            result.put("paidOrders", 0);
            result.put("paidAmount", 0);
            result.put("avgOrderAmount", 0);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getTrend(LocalDate startDate, LocalDate endDate, String type) {
        List<Map<String, Object>> trend = orderMapper.selectDailyTrend(startDate, endDate);
        return trend != null ? trend : new ArrayList<>();
    }

    @Override
    public boolean updateStatus(Long id, Integer status, String remark) {
        if (id == null || status == null) {
            return false;
        }
        return orderMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean delivery(Long id, String logisticsCompany, String logisticsNo) {
        if (id == null) {
            return false;
        }
        return orderMapper.updateDelivery(id) > 0;
    }

    @Override
    public boolean cancel(Long id, String reason) {
        if (id == null) {
            return false;
        }
        return orderMapper.updateCancel(id) > 0;
    }
}
