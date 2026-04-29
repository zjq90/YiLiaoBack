package com.yiliao.admin.service;

import com.yiliao.admin.entity.ArticleCategory;

import java.util.List;

public interface ArticleCategoryService {

    ArticleCategory getById(Long id);

    List<ArticleCategory> getList(String name, Integer status);

    boolean save(ArticleCategory category);

    boolean update(ArticleCategory category);

    boolean updateStatus(Long id, Integer status);

    boolean removeById(Long id);

    boolean removeByIds(List<Long> ids);
}
