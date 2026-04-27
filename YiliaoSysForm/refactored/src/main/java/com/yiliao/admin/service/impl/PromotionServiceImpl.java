package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Promotion;
import com.yiliao.admin.mapper.PromotionMapper;
import com.yiliao.admin.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PromotionServiceImpl implements PromotionService {

    @Autowired
    private PromotionMapper promotionMapper;

    @Override
    public Promotion getById(Long id) {
        if (id == null) {
            return null;
        }
        return promotionMapper.selectById(id);
    }

    @Override
    public List<Promotion> getList(String name, Integer type, Integer status) {
        return promotionMapper.selectList(
                StringUtils.hasText(name) ? name : null,
                type,
                status
        );
    }

    @Override
    public boolean save(Promotion promotion) {
        if (promotion == null) {
            return false;
        }
        if (promotion.getType() == null) {
            throw new IllegalArgumentException("活动类型不能为空");
        }
        if (promotion.getProductId() == null) {
            throw new IllegalArgumentException("请选择商品");
        }
        if (promotion.getPromotionPrice() == null) {
            throw new IllegalArgumentException("活动价格不能为空");
        }
        if (promotion.getStartTime() == null || promotion.getEndTime() == null) {
            throw new IllegalArgumentException("请设置活动起止时间");
        }
        if (promotion.getStartTime().isAfter(promotion.getEndTime())) {
            throw new IllegalArgumentException("活动开始时间不能晚于结束时间");
        }

        if (promotion.getStatus() == null) {
            promotion.setStatus(1);
        }
        if (promotion.getStock() == null) {
            promotion.setStock(0);
        }
        if (promotion.getSold() == null) {
            promotion.setSold(0);
        }
        if (promotion.getType() == 1 && promotion.getBargainDays() == null) {
            promotion.setBargainDays(7);
        }

        return promotionMapper.insert(promotion) > 0;
    }

    @Override
    public boolean update(Promotion promotion) {
        if (promotion == null || promotion.getId() == null) {
            return false;
        }
        return promotionMapper.update(promotion) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return promotionMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        Promotion promotion = promotionMapper.selectById(id);
        if (promotion != null) {
            LocalDateTime now = LocalDateTime.now();
            if (promotion.getStartTime() != null && now.isAfter(promotion.getStartTime())
                    && (promotion.getEndTime() == null || now.isBefore(promotion.getEndTime()))) {
                if (promotion.getSold() != null && promotion.getSold() > 0) {
                    throw new IllegalArgumentException("活动进行中且已有销量，无法删除");
                }
            }
        }
        return promotionMapper.deleteById(id) > 0;
    }

    @Override
    public boolean checkProductHasActivePromotion(Long productId, Integer type, Long excludeId) {
        if (productId == null || type == null) {
            return false;
        }
        int count = promotionMapper.countActivePromotionByProductId(productId, type, excludeId);
        return count > 0;
    }
}