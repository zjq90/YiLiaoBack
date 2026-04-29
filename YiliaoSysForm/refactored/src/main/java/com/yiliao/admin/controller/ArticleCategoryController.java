package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.ArticleCategory;
import com.yiliao.admin.service.ArticleCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/article/category")
public class ArticleCategoryController {

    @Autowired
    private ArticleCategoryService articleCategoryService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<ArticleCategory>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        List<ArticleCategory> list = articleCategoryService.getList(
                StringUtils.hasText(name) ? name : null,
                status
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<ArticleCategory> getById(@PathVariable Long id) {
        ArticleCategory category = articleCategoryService.getById(id);
        return Result.success(category);
    }

    @PostMapping
    @ResponseBody
    public Result<Boolean> add(@RequestBody ArticleCategory category) {
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        try {
            boolean success = articleCategoryService.save(category);
            return success ? Result.success(true) : Result.error("添加失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody ArticleCategory category) {
        ArticleCategory existCategory = articleCategoryService.getById(category.getId());
        if (existCategory == null) {
            return Result.error("分类不存在");
        }
        boolean success = articleCategoryService.update(category);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = articleCategoryService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = articleCategoryService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    @ResponseBody
    public Result<Boolean> batchDelete(@RequestParam List<Long> ids) {
        boolean success = articleCategoryService.removeByIds(ids);
        return success ? Result.success(true) : Result.error("批量删除失败");
    }
}
