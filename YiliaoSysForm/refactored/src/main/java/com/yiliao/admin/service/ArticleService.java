package com.yiliao.admin.service;

import com.yiliao.admin.entity.Article;

import java.util.List;

public interface ArticleService {

    Article getById(Long id);

    List<Article> getList(String title, Long categoryId, Integer status, Integer isTop, Integer isHot);

    boolean save(Article article);

    boolean update(Article article);

    boolean updateStatus(Long id, Integer status);

    boolean removeById(Long id);

    boolean removeByIds(List<Long> ids);
}
