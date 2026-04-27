package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Product;
import com.yiliao.admin.mapper.ProductMapper;
import com.yiliao.admin.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Product getById(Long id) {
        if (id == null) {
            return null;
        }
        return productMapper.selectById(id);
    }

    @Override
    public List<Product> getList(String name, Long categoryId, Integer status) {
        return productMapper.selectList(
                StringUtils.hasText(name) ? name : null,
                categoryId,
                status
        );
    }

    @Override
    public List<Product> getListWithCategoryName(String name, Long categoryId, Integer status) {
        List<Product> products = getList(name, categoryId, status);
        if (products != null && !products.isEmpty()) {
            for (Product product : products) {
                if (product.getCategoryId() != null) {
                    String categoryName = productMapper.selectCategoryNameById(product.getCategoryId());
                    product.setCategoryName(categoryName);
                }
            }
        }
        return products;
    }

    @Override
    public boolean save(Product product) {
        if (product == null) {
            return false;
        }
        if (!StringUtils.hasText(product.getName())) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        if (product.getCategoryId() == null) {
            throw new IllegalArgumentException("请选择分类");
        }
        if (product.getPrice() == null) {
            throw new IllegalArgumentException("商品价格不能为空");
        }

        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }

        return productMapper.insert(product) > 0;
    }

    @Override
    public boolean update(Product product) {
        if (product == null || product.getId() == null) {
            return false;
        }
        return productMapper.update(product) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return productMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty() || status == null) {
            return false;
        }
        for (Long id : ids) {
            productMapper.updateStatus(id, status);
        }
        return true;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        return productMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        for (Long id : ids) {
            productMapper.deleteById(id);
        }
        return true;
    }
}