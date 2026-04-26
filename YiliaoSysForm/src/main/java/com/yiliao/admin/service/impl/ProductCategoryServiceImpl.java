package com.yiliao.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.ProductCategory;
import com.yiliao.admin.mapper.ProductCategoryMapper;
import com.yiliao.admin.service.ProductCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Override
    public List<ProductCategory> treeList() {
        List<ProductCategory> allList = this.lambdaQuery()
                .orderByAsc(ProductCategory::getSort)
                .orderByDesc(ProductCategory::getCreateTime)
                .list();

        Map<Long, List<ProductCategory>> groupByParent = allList.stream()
                .collect(Collectors.groupingBy(ProductCategory::getParentId));

        allList.forEach(category -> {
            category.setChildren(groupByParent.getOrDefault(category.getId(), new ArrayList<>()));
        });

        return allList.stream()
                .filter(c -> c.getParentId() == 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductCategory> listByParentId(Long parentId) {
        return this.lambdaQuery()
                .eq(ProductCategory::getParentId, parentId)
                .orderByAsc(ProductCategory::getSort)
                .list();
    }

    @Override
    public Page<ProductCategory> pageList(PageQuery pageQuery, String name, Integer status) {
        Page<ProductCategory> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(ProductCategory::getName, name);
        }
        if (status != null) {
            wrapper.eq(ProductCategory::getStatus, status);
        }
        wrapper.orderByAsc(ProductCategory::getSort)
                .orderByDesc(ProductCategory::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        ProductCategory category = new ProductCategory();
        category.setId(id);
        category.setStatus(status);
        return this.updateById(category);
    }

    @Override
    public boolean hasChildren(Long id) {
        return this.lambdaQuery()
                .eq(ProductCategory::getParentId, id)
                .count() > 0;
    }

    @Override
    public boolean checkNameUnique(String name, Long parentId, Long excludeId) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getName, name);
        wrapper.eq(ProductCategory::getParentId, parentId);
        if (excludeId != null) {
            wrapper.ne(ProductCategory::getId, excludeId);
        }
        return this.count(wrapper) == 0;
    }
}
