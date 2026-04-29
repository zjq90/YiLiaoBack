package com.yiliao.admin.controller;

import com.yiliao.admin.common.Result;
import com.yiliao.admin.entity.Article;
import com.yiliao.admin.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<Article>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isTop,
            @RequestParam(required = false) Integer isHot) {
        List<Article> list = articleService.getList(
                StringUtils.hasText(title) ? title : null,
                categoryId,
                status,
                isTop,
                isHot
        );
        return Result.success(list);
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Result<Article> getById(@PathVariable Long id) {
        Article article = articleService.getById(id);
        return Result.success(article);
    }

    @PostMapping
    @ResponseBody
    public Result<Boolean> add(@RequestBody Article article) {
        try {
            boolean success = articleService.save(article);
            return success ? Result.success(true) : Result.error("添加失败");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    @ResponseBody
    public Result<Boolean> update(@RequestBody Article article) {
        Article existArticle = articleService.getById(article.getId());
        if (existArticle == null) {
            return Result.error("文章不存在");
        }
        boolean success = articleService.update(article);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @PutMapping("/status/{id}")
    @ResponseBody
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = articleService.updateStatus(id, status);
        return success ? Result.success(true) : Result.error("更新状态失败");
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = articleService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }

    @DeleteMapping("/batch")
    @ResponseBody
    public Result<Boolean> batchDelete(@RequestParam List<Long> ids) {
        boolean success = articleService.removeByIds(ids);
        return success ? Result.success(true) : Result.error("批量删除失败");
    }
}
