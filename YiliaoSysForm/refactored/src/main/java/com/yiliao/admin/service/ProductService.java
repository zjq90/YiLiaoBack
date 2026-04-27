package com.yiliao.admin.service;

import com.yiliao.admin.entity.Product;

import java.util.List;

public interface ProductService {

    Product getById(Long id);

    List<Product> getList(String name, Long categoryId, Integer status);

    List<Product> getListWithCategoryName(String name, Long categoryId, Integer status);

    boolean save(Product product);

    boolean update(Product product);

    boolean updateStatus(Long id, Integer status);

    boolean batchUpdateStatus(List<Long> ids, Integer status);

    boolean removeById(Long id);

    boolean removeByIds(List<Long> ids);
}
