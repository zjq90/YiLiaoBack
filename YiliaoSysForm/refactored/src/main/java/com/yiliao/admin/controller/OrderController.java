package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Orders;
import com.yiliao.admin.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<Orders>> list(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Orders> list = orderService.getList(
                StringUtils.hasText(orderNo) ? orderNo : null,
                customerId,
                supplierId,
                status,
                orderType,
                startDate,
                endDate
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<Orders> getById(@PathVariable Long id) {
        Orders order = orderService.getByIdWithItems(id);
        return Result.success(order);
    }

    @GetMapping("/statistics/overview")
    @ResponseBody
    public Result<Map<String, Object>> getOverview(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Map<String, Object> overview = orderService.getOverview(startDate, endDate);
        return Result.success(overview);
    }

    @GetMapping("/statistics/trend")
    @ResponseBody
    public Result<List<Map<String, Object>>> getTrend(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false, defaultValue = "day") String type) {
        List<Map<String, Object>> trend = orderService.getTrend(startDate, endDate, type);
        return Result.success(trend);
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status,
                                         @RequestParam(required = false) String remark) {
        boolean success = orderService.updateStatus(id, status, remark);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping("/delivery/{id}")
    @ResponseBody
    public Result<Boolean> delivery(@PathVariable Long id,
                                     @RequestParam(required = false) String logisticsCompany,
                                     @RequestParam(required = false) String logisticsNo) {
        boolean success = orderService.delivery(id, logisticsCompany, logisticsNo);
        return success ? Result.success(true) : Result.error("发货失败");
    }

    @PutMapping("/cancel/{id}")
    @ResponseBody
    public Result<Boolean> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        boolean success = orderService.cancel(id, reason);
        return success ? Result.success(true) : Result.error("取消订单失败");
    }
}
