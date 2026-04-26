package com.yiliao.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Product;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService extends IService<Product> {

    Page<Product> pageList(PageQuery pageQuery, String name, Long categoryId, Integer status);

    boolean updateStatus(Long id, Integer status);

    boolean batchUpdateStatus(List<Long> ids, Integer status);

    List<Product> listByIdsWithCategoryName(List<Long> ids);

    String importProducts(MultipartFile file) throws Exception;
}
