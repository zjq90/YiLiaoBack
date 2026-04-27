package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.ProductCategory;
import com.yiliao.admin.mapper.ProductCategoryMapper;
import com.yiliao.admin.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProductCategoryServiceImpl implements ProductCategoryService {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @Override
    public ProductCategory getById(Long id) {
        if (id == null) {
            return null;
        }
        return productCategoryMapper.selectById(id);
    }

    @Override
    public List<ProductCategory> getList(String name, Integer status) {
        return productCategoryMapper.selectList(
                StringUtils.hasText(name) ? name : null,
                status
        );
    }

    @Override
    public List<ProductCategory> getListByParentId(Long parentId) {
        if (parentId == null) {
            parentId = 0L;
        }
        return productCategoryMapper.selectByParentId(parentId);
    }

    @Override
    public List<ProductCategory> getTreeList() {
        List<ProductCategory> allCategories = productCategoryMapper.selectAll();
        if (allCategories == null || allCategories.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, List<ProductCategory>> childrenMap = new HashMap<>();
        List<ProductCategory> rootCategories = new ArrayList<>();

        for (ProductCategory category : allCategories) {
            Long parentId = category.getParentId();
            if (parentId == null || parentId == 0) {
                rootCategories.add(category);
            } else {
                if (!childrenMap.containsKey(parentId)) {
                    childrenMap.put(parentId, new ArrayList<>());
                }
                childrenMap.get(parentId).add(category);
            }
        }

        buildTree(rootCategories, childrenMap);
        return rootCategories;
    }

    private void buildTree(List<ProductCategory> categories, Map<Long, List<ProductCategory>> childrenMap) {
        for (ProductCategory category : categories) {
            List<ProductCategory> children = childrenMap.get(category.getId());
            if (children != null && !children.isEmpty()) {
                category.setChildren(children);
                buildTree(children, childrenMap);
            }
        }
    }

    @Override
    public boolean save(ProductCategory productCategory) {
        if (productCategory == null) {
            return false;
        }
        if (!StringUtils.hasText(productCategory.getName())) {
            throw new IllegalArgumentException("分类名称不能为空");
        }

        Long parentId = productCategory.getParentId();
        if (parentId == null) {
            parentId = 0L;
            productCategory.setParentId(0L);
        }

        if (!checkNameUnique(productCategory.getName(), parentId, null)) {
            throw new IllegalArgumentException("同级分类名称已存在");
        }

        if (parentId == 0) {
            productCategory.setLevel(1);
        } else {
            ProductCategory parent = productCategoryMapper.selectById(parentId);
            if (parent == null) {
                throw new IllegalArgumentException("父分类不存在");
            }
            productCategory.setLevel(parent.getLevel() + 1);
        }

        if (productCategory.getStatus() == null) {
            productCategory.setStatus(1);
        }
        if (productCategory.getSort() == null) {
            productCategory.setSort(0);
        }

        return productCategoryMapper.insert(productCategory) > 0;
    }

    @Override
    public boolean update(ProductCategory productCategory) {
        if (productCategory == null || productCategory.getId() == null) {
            return false;
        }

        ProductCategory existCategory = productCategoryMapper.selectById(productCategory.getId());
        if (existCategory == null) {
            throw new IllegalArgumentException("分类不存在");
        }

        Long parentId = productCategory.getParentId();
        if (parentId == null) {
            parentId = existCategory.getParentId();
            productCategory.setParentId(parentId);
        }

        if (productCategory.getName() != null) {
            if (!checkNameUnique(productCategory.getName(), parentId, productCategory.getId())) {
                throw new IllegalArgumentException("同级分类名称已存在");
            }
        }

        if (!parentId.equals(existCategory.getParentId())) {
            if (parentId == 0) {
                productCategory.setLevel(1);
            } else {
                ProductCategory parent = productCategoryMapper.selectById(parentId);
                if (parent == null) {
                    throw new IllegalArgumentException("父分类不存在");
                }
                productCategory.setLevel(parent.getLevel() + 1);
            }
        }

        return productCategoryMapper.update(productCategory) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return productCategoryMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        if (hasChildren(id)) {
            throw new IllegalArgumentException("该分类下存在子分类，无法删除");
        }
        return productCategoryMapper.deleteById(id) > 0;
    }

    @Override
    public boolean hasChildren(Long id) {
        if (id == null) {
            return false;
        }
        int count = productCategoryMapper.countChildrenByParentId(id);
        return count > 0;
    }

    @Override
    public boolean checkNameUnique(String name, Long parentId, Long excludeId) {
        if (!StringUtils.hasText(name) || parentId == null) {
            return false;
        }
        int count = productCategoryMapper.countByNameAndParentId(name, parentId, excludeId);
        return count == 0;
    }
}