package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.Article;
import com.yiliao.admin.mapper.ArticleMapper;
import com.yiliao.admin.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public Article getById(Long id) {
        if (id == null) {
            return null;
        }
        return articleMapper.selectById(id);
    }

    @Override
    public List<Article> getList(String title, Long categoryId, Integer status, Integer isTop, Integer isHot) {
        return articleMapper.selectList(
                StringUtils.hasText(title) ? title : null,
                categoryId,
                status,
                isTop,
                isHot
        );
    }

    @Override
    public boolean save(Article article) {
        if (article == null) {
            return false;
        }
        if (!StringUtils.hasText(article.getTitle())) {
            throw new IllegalArgumentException("文章标题不能为空");
        }
        if (article.getStatus() == null) {
            article.setStatus(0);
        }
        if (article.getIsTop() == null) {
            article.setIsTop(0);
        }
        if (article.getIsHot() == null) {
            article.setIsHot(0);
        }
        if (article.getViewCount() == null) {
            article.setViewCount(0);
        }
        if (article.getLikeCount() == null) {
            article.setLikeCount(0);
        }
        return articleMapper.insert(article) > 0;
    }

    @Override
    public boolean update(Article article) {
        if (article == null || article.getId() == null) {
            return false;
        }
        return articleMapper.update(article) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return articleMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        return articleMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        for (Long id : ids) {
            articleMapper.deleteById(id);
        }
        return true;
    }
}
