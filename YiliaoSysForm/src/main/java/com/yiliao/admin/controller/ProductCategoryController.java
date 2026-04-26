package com.yiliao.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yiliao.admin.common.PageQuery;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.ProductCategory;
import com.yiliao.admin.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/category")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    @GetMapping("/tree")
    public Result<List<ProductCategory>> treeList() {
        List<ProductCategory> tree = productCategoryService.treeList();
        return Result.success(tree);
    }

    @GetMapping("/list/{parentId}")
    public Result<List<ProductCategory>> listByParentId(@PathVariable Long parentId) {
        List<ProductCategory> list = productCategoryService.listByParentId(parentId);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<ProductCategory>> pageList(PageQuery pageQuery,
                                                    @RequestParam(required = false) String name,
                                                    @RequestParam(required = false) Integer status) {
        Page<ProductCategory> page = productCategoryService.pageList(pageQuery, name, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<ProductCategory> getById(@PathVariable Long id) {
        ProductCategory category = productCategoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody ProductCategory category) {
        Long parentId = category.getParentId() == null ? 0 : category.getParentId();
        category.setParentId(parentId);

        if (!productCategoryService.checkNameUnique(category.getName(), parentId, null)) {
            return Result.error("同级分类名称已存在");
        }

        if (parentId == 0) {
            category.setLevel(1);
        } else {
            ProductCategory parent = productCategoryService.getById(parentId);
            if (parent == null) {
                return Result.error("父分类不存在");
            }
            category.setLevel(parent.getLevel() + 1);
        }

        category.setStatus(1);
        boolean success = productCategoryService.save(category);
        return success ? Result.success(true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody ProductCategory category) {
        ProductCategory existCategory = productCategoryService.getById(category.getId());
        if (existCategory == null) {
            return Result.error("分类不存在");
        }

        Long parentId = category.getParentId() == null ? existCategory.getParentId() : category.getParentId();
        category.setParentId(parentId);

        if (!productCategoryService.checkNameUnique(category.getName(), parentId, category.getId())) {
            return Result.error("同级分类名称已存在");
        }

        if (parentId != null && !parentId.equals(existCategory.getParentId())) {
            if (parentId == 0) {
                category.setLevel(1);
            } else {
                ProductCategory parent = productCategoryService.getById(parentId);
                if (parent == null) {
                    return Result.error("父分类不存在");
                }
                category.setLevel(parent.getLevel() + 1);
            }
        }

        boolean success = productCategoryService.updateById(category);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = productCategoryService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (productCategoryService.hasChildren(id)) {
            return Result.error("该分类下存在子分类，无法删除");
        }
        boolean success = productCategoryService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
