package com.yiliao.admin.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Product;
import com.yiliao.admin.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/page")
    public Result<Page<Product>> pageList(PageQuery pageQuery,
                                            @RequestParam(required = false) String name,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) Integer status) {
        Page<Product> page = productService.pageList(pageQuery, name, categoryId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getById(id);
        return Result.success(product);
    }

    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody Product product) {
        product.setStatus(1);
        product.setSales(0);
        if (product.getStock() == null) {
            product.setStock(0);
        }
        boolean success = productService.save(product);
        return success ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody Product product) {
        Product existProduct = productService.getById(product.getId());
        if (existProduct == null) {
            return Result.error("商品不存在");
        }
        boolean success = productService.updateById(product);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = productService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping("/batch-status")
    public Result<Boolean> batchUpdateStatus(@RequestParam List<Long> ids, @RequestParam Integer status) {
        boolean success = productService.batchUpdateStatus(ids, status);
        return success ? Result.success(true) : Result.error("批量更新状态失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = productService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Boolean> batchDelete(@RequestParam List<Long> ids) {
        boolean success = productService.removeByIds(ids);
        return success ? Result.success(true) : Result.error("批量删除失败");
    }

    @PostMapping("/import")
    public Result<String> importProducts(@RequestParam("file") MultipartFile file) {
        try {
            String result = productService.importProducts(file);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("商品导入模板", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), Product.class)
                .sheet("商品列表")
                .doWrite(Collections.emptyList());
    }

    @PostMapping("/export")
    public void exportProducts(@RequestBody List<Long> ids, HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("商品数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        List<Product> products;
        if (ids != null && !ids.isEmpty()) {
            products = productService.listByIdsWithCategoryName(ids);
        } else {
            products = productService.list();
        }

        EasyExcel.write(response.getOutputStream(), Product.class)
                .sheet("商品列表")
                .doWrite(products);
    }
}
