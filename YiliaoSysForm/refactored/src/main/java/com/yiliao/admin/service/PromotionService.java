package com.yiliao.admin.service;

import com.yiliao.admin.entity.Promotion;

import java.util.List;

public interface PromotionService {

    Promotion getById(Long id);

    List<Promotion> getList(String name, Integer type, Integer status);

    boolean save(Promotion promotion);

    boolean update(Promotion promotion);

    boolean updateStatus(Long id, Integer status);

    boolean removeById(Long id);

    boolean checkProductHasActivePromotion(Long productId, Integer type, Long excludeId);
}
