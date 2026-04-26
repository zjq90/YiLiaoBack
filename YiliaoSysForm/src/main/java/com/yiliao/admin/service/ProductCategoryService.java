package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.ProductCategory;

import java.util.List;

public interface ProductCategoryService extends IService<ProductCategory> {

    List<ProductCategory> treeList();

    List<ProductCategory> listByParentId(Long parentId);

    Page<ProductCategory> pageList(PageQuery pageQuery, String name, Integer status);

    boolean updateStatus(Long id, Integer status);

    boolean hasChildren(Long id);

    boolean checkNameUnique(String name, Long parentId, Long excludeId);
}
