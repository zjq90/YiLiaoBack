package com.yiliao.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.entity.Product;
import com.yiliao.admin.entity.ProductCategory;
import com.yiliao.admin.entity.ProductImportDTO;
import com.yiliao.admin.mapper.ProductMapper;
import com.yiliao.admin.service.ProductCategoryService;
import com.yiliao.admin.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductCategoryService productCategoryService;

    @Override
    public Page<Product> pageList(PageQuery pageQuery, String name, Long categoryId, Integer status) {
        Page<Product> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(Product::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> resultPage = this.page(page, wrapper);

        if (CollUtil.isNotEmpty(resultPage.getRecords())) {
            List<Long> categoryIds = resultPage.getRecords().stream()
                    .map(Product::getCategoryId)
                    .distinct()
                    .collect(Collectors.toList());
            List<ProductCategory> categories = productCategoryService.listByIds(categoryIds);
            Map<Long, String> categoryNameMap = categories.stream()
                    .collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName));
            resultPage.getRecords().forEach(p -> p.setCategoryName(categoryNameMap.get(p.getCategoryId())));
        }
        return resultPage;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        return this.updateById(product);
    }

    @Override
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        Product product = new Product();
        product.setStatus(status);
        return this.update(product, new LambdaQueryWrapper<Product>().in(Product::getId, ids));
    }

    @Override
    public List<Product> listByIdsWithCategoryName(List<Long> ids) {
        List<Product> products = this.listByIds(ids);
        if (CollUtil.isNotEmpty(products)) {
            List<Long> categoryIds = products.stream()
                    .map(Product::getCategoryId)
                    .distinct()
                    .collect(Collectors.toList());
            List<ProductCategory> categories = productCategoryService.listByIds(categoryIds);
            Map<Long, String> categoryNameMap = categories.stream()
                    .collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName));
            products.forEach(p -> p.setCategoryName(categoryNameMap.get(p.getCategoryId())));
        }
        return products;
    }

    @Override
    public String importProducts(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要导入的文件");
        }

        List<ProductImportDTO> importList = new ArrayList<>();
        try {
            EasyExcel.read(file.getInputStream(), ProductImportDTO.class, new AnalysisEventListener<ProductImportDTO>() {
                @Override
                public void invoke(ProductImportDTO data, AnalysisContext context) {
                    importList.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                }
            }).sheet().doRead();
        } catch (IOException e) {
            throw new Exception("文件读取失败：" + e.getMessage());
        }

        if (CollUtil.isEmpty(importList)) {
            throw new IllegalArgumentException("导入的Excel中没有有效数据");
        }

        List<String> categoryNames = importList.stream()
                .map(ProductImportDTO::getCategoryName)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());

        List<ProductCategory> categories = productCategoryService.lambdaQuery()
                .in(ProductCategory::getName, categoryNames)
                .list();
        Map<String, Long> categoryIdMap = categories.stream()
                .collect(Collectors.toMap(ProductCategory::getName, ProductCategory::getId));

        List<Product> products = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        int rowNum = 2;

        for (ProductImportDTO dto : importList) {
            if (!StringUtils.hasText(dto.getName())) {
                errorMessages.add("第" + rowNum + "行：商品名称不能为空");
                rowNum++;
                continue;
            }
            if (!StringUtils.hasText(dto.getCategoryName())) {
                errorMessages.add("第" + rowNum + "行：分类名称不能为空");
                rowNum++;
                continue;
            }
            if (!categoryIdMap.containsKey(dto.getCategoryName())) {
                errorMessages.add("第" + rowNum + "行：分类名称'" + dto.getCategoryName() + "'不存在");
                rowNum++;
                continue;
            }
            if (dto.getPrice() == null) {
                errorMessages.add("第" + rowNum + "行：商品价格不能为空");
                rowNum++;
                continue;
            }

            Product product = new Product();
            BeanUtils.copyProperties(dto, product);
            product.setCategoryId(categoryIdMap.get(dto.getCategoryName()));
            product.setStatus(1);
            product.setSales(0);
            if (product.getStock() == null) {
                product.setStock(0);
            }
            products.add(product);
            rowNum++;
        }

        if (!errorMessages.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", errorMessages));
        }

        if (CollUtil.isNotEmpty(products)) {
            this.saveBatch(products);
        }

        return "成功导入 " + products.size() + " 条商品数据";
    }
}
