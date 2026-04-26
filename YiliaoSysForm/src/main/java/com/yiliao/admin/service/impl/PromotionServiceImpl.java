package com.yiliao.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Product;
import com.yiliao.admin.entity.Promotion;
import com.yiliao.admin.mapper.PromotionMapper;
import com.yiliao.admin.service.ProductService;
import com.yiliao.admin.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionMapper, Promotion> implements PromotionService {

    @Autowired
    private ProductService productService;

    @Override
    public Page<Promotion> pageList(PageQuery pageQuery, String name, Integer type, Integer status) {
        Page<Promotion> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Promotion::getName, name);
        }
        if (type != null) {
            wrapper.eq(Promotion::getType, type);
        }
        if (status != null) {
            wrapper.eq(Promotion::getStatus, status);
        }
        wrapper.orderByDesc(Promotion::getCreateTime);
        Page<Promotion> resultPage = this.page(page, wrapper);

        if (CollUtil.isNotEmpty(resultPage.getRecords())) {
            List<Long> productIds = resultPage.getRecords().stream()
                    .map(Promotion::getProductId)
                    .distinct()
                    .collect(Collectors.toList());
            List<Product> products = productService.listByIds(productIds);
            Map<Long, Product> productMap = products.stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));

            resultPage.getRecords().forEach(p -> {
                Product product = productMap.get(p.getProductId());
                if (product != null) {
                    p.setProductName(product.getName());
                    p.setProductPrice(product.getPrice());
                }
                if (p.getType() != null) {
                    p.setTypeName(p.getType() == 1 ? "砍价活动" : "秒杀活动");
                }
            });
        }
        return resultPage;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Promotion promotion = new Promotion();
        promotion.setId(id);
        promotion.setStatus(status);
        return this.updateById(promotion);
    }

    @Override
    public boolean checkProductHasActivePromotion(Long productId, Integer type, Long excludeId) {
        LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Promotion::getProductId, productId);
        wrapper.eq(Promotion::getType, type);
        wrapper.eq(Promotion::getStatus, 1);
        wrapper.ge(Promotion::getEndTime, LocalDateTime.now());
        if (excludeId != null) {
            wrapper.ne(Promotion::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }
}
