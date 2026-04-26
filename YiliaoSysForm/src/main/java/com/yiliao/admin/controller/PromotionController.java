package com.yiliao.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Product;
import com.yiliao.admin.entity.Promotion;
import com.yiliao.admin.service.ProductService;
import com.yiliao.admin.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/promotion")
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private ProductService productService;

    @GetMapping("/page")
    public Result<Page<Promotion>> pageList(PageQuery pageQuery,
                                              @RequestParam(required = false) String name,
                                              @RequestParam(required = false) Integer type,
                                              @RequestParam(required = false) Integer status) {
        Page<Promotion> page = promotionService.pageList(pageQuery, name, type, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Promotion> getById(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        if (promotion != null) {
            Product product = productService.getById(promotion.getProductId());
            if (product != null) {
                promotion.setProductName(product.getName());
                promotion.setProductPrice(product.getPrice());
            }
            promotion.setTypeName(promotion.getType() == 1 ? "砍价活动" : "秒杀活动");
        }
        return Result.success(promotion);
    }

    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody Promotion promotion) {
        if (promotion.getType() == null) {
            return Result.error("请选择活动类型");
        }
        if (promotion.getProductId() == null) {
            return Result.error("请选择商品");
        }

        Product product = productService.getById(promotion.getProductId());
        if (product == null) {
            return Result.error("商品不存在");
        }
        if (product.getStatus() == 0) {
            return Result.error("商品已下架，无法创建活动");
        }

        if (promotion.getPromotionPrice() == null || promotion.getPromotionPrice().compareTo(product.getPrice()) >= 0) {
            return Result.error("活动价格必须低于商品原价");
        }

        if (promotion.getStartTime() == null || promotion.getEndTime() == null) {
            return Result.error("请设置活动起止时间");
        }
        if (promotion.getStartTime().isAfter(promotion.getEndTime())) {
            return Result.error("活动开始时间不能晚于结束时间");
        }

        if (promotionService.checkProductHasActivePromotion(promotion.getProductId(), promotion.getType(), null)) {
            return Result.error("该商品已存在进行中的同类型活动");
        }

        if (promotion.getType() == 1) {
            if (promotion.getMinBargainPrice() == null) {
                return Result.error("砍价活动请设置最低价");
            }
            if (promotion.getMinBargainPrice().compareTo(promotion.getPromotionPrice()) >= 0) {
                return Result.error("砍价最低价必须低于活动价格");
            }
            if (promotion.getBargainDays() == null) {
                promotion.setBargainDays(7);
            }
        }

        if (promotion.getStock() == null) {
            promotion.setStock(0);
        }
        promotion.setSold(0);
        promotion.setStatus(1);

        boolean success = promotionService.save(promotion);
        return success ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody Promotion promotion) {
        Promotion existPromotion = promotionService.getById(promotion.getId());
        if (existPromotion == null) {
            return Result.error("活动不存在");
        }

        if (promotion.getProductId() != null && !promotion.getProductId().equals(existPromotion.getProductId())) {
            Product product = productService.getById(promotion.getProductId());
            if (product == null) {
                return Result.error("商品不存在");
            }
            if (product.getStatus() == 0) {
                return Result.error("商品已下架，无法创建活动");
            }

            if (promotion.getPromotionPrice() != null && promotion.getPromotionPrice().compareTo(product.getPrice()) >= 0) {
                return Result.error("活动价格必须低于商品原价");
            }

            if (promotionService.checkProductHasActivePromotion(promotion.getProductId(),
                    promotion.getType() != null ? promotion.getType() : existPromotion.getType(),
                    promotion.getId())) {
                return Result.error("该商品已存在进行中的同类型活动");
            }
        }

        if (promotion.getStartTime() != null && promotion.getEndTime() != null) {
            if (promotion.getStartTime().isAfter(promotion.getEndTime())) {
                return Result.error("活动开始时间不能晚于结束时间");
            }
        }

        boolean success = promotionService.updateById(promotion);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = promotionService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        if (promotion != null) {
            LocalDateTime now = LocalDateTime.now();
            if (promotion.getStartTime() != null && now.isAfter(promotion.getStartTime())
                    && (promotion.getEndTime() == null || now.isBefore(promotion.getEndTime()))) {
                if (promotion.getSold() != null && promotion.getSold() > 0) {
                    return Result.error("活动进行中且已有销量，无法删除");
                }
            }
        }
        boolean success = promotionService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
