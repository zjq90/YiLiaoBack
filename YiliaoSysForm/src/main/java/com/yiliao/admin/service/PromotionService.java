package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Promotion;

public interface PromotionService extends IService<Promotion> {

    Page<Promotion> pageList(PageQuery pageQuery, String name, Integer type, Integer status);

    boolean updateStatus(Long id, Integer status);

    boolean checkProductHasActivePromotion(Long productId, Integer type, Long excludeId);
}
