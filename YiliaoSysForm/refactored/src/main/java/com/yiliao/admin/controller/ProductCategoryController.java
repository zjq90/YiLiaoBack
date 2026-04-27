package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.ProductCategory;
import com.yiliao.admin.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    @GetMapping("/tree")
    @ResponseBody
    public Result<List<ProductCategory>> treeList() {
        List<ProductCategory> tree = productCategoryService.getTreeList();
        return Result.success(tree);
    }

    @GetMapping("/list/{parentId}")
    @ResponseBody
    public Result<List<ProductCategory>> listByParentId(@PathVariable Long parentId) {
        List<ProductCategory> list = productCategoryService.getListByParentId(parentId);
        return Result.success(list);
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<ProductCategory>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        List<ProductCategory> list = productCategoryService.getList(
                StringUtils.hasText(name) ? name : null,
                status
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<ProductCategory> getById(@PathVariable Long id) {
        ProductCategory category = productCategoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping
    @ResponseBody
    public Result<Boolean> add(@RequestBody ProductCategory category) {
        try {
            boolean success = productCategoryService.save(category);
            return success ? Result.success(true) : Result.error("添加失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody ProductCategory category) {
        ProductCategory existCategory = productCategoryService.getById(category.getId());
        if (existCategory == null) {
            return Result.error("分类不存在");
        }
        try {
            boolean success = productCategoryService.update(category);
            return success ? Result.success(true) : Result.error("更新失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = productCategoryService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        if (productCategoryService.hasChildren(id)) {
            return Result.error("该分类下存在子分类，无法删除");
        }
        boolean success = productCategoryService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
