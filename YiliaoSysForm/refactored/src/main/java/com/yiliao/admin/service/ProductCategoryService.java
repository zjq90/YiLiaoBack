package com.yiliao.admin.service;

import com.yiliao.admin.entity.ProductCategory;

import java.util.List;

public interface ProductCategoryService {

    ProductCategory getById(Long id);

    List<ProductCategory> getList(String name, Integer status);

    List<ProductCategory> getListByParentId(Long parentId);

    List<ProductCategory> getTreeList();

    boolean save(ProductCategory productCategory);

    boolean update(ProductCategory productCategory);

    boolean updateStatus(Long id, Integer status);

    boolean removeById(Long id);

    boolean hasChildren(Long id);

    boolean checkNameUnique(String name, Long parentId, Long excludeId);
}
