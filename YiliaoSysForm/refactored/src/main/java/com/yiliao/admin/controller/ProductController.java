package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Product;
import com.yiliao.admin.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<Product>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        List<Product> list = productService.getListWithCategoryName(
                StringUtils.hasText(name) ? name : null,
                categoryId,
                status
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<Product> getById(@PathVariable Long id) {
        Product product = productService.getById(id);
        return Result.success(product);
    }

    @PostMapping
    @ResponseBody
    public Result<Boolean> add(@RequestBody Product product) {
        product.setStatus(1);
        product.setSales(0);
        if (product.getStock() == null) {
            product.setStock(0);
        }
        try {
            boolean success = productService.save(product);
            return success ? Result.success(true) : Result.error("添加失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody Product product) {
        Product existProduct = productService.getById(product.getId());
        if (existProduct == null) {
            return Result.error("商品不存在");
        }
        boolean success = productService.update(product);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = productService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @PutMapping("/batch-status")
    @ResponseBody
    public Result<Boolean> batchUpdateStatus(@RequestParam List<Long> ids, @RequestParam Integer status) {
        boolean success = productService.batchUpdateStatus(ids, status);
        return success ? Result.success(true) : Result.error("批量更新状态失败");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = productService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    @ResponseBody
    public Result<Boolean> batchDelete(@RequestParam List<Long> ids) {
        boolean success = productService.removeByIds(ids);
        return success ? Result.success(true) : Result.error("批量删除失败");
    }
}
