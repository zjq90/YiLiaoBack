package com.yiliao.admin.service.impl;

import com.yiliao.admin.entity.ArticleCategory;
import com.yiliao.admin.mapper.ArticleCategoryMapper;
import com.yiliao.admin.service.ArticleCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class ArticleCategoryServiceImpl implements ArticleCategoryService {

    @Autowired
    private ArticleCategoryMapper articleCategoryMapper;

    @Override
    public ArticleCategory getById(Long id) {
        if (id == null) {
            return null;
        }
        return articleCategoryMapper.selectById(id);
    }

    @Override
    public List<ArticleCategory> getList(String name, Integer status) {
        return articleCategoryMapper.selectList(
                StringUtils.hasText(name) ? name : null,
                status
        );
    }

    @Override
    public boolean save(ArticleCategory category) {
        if (category == null) {
            return false;
        }
        if (!StringUtils.hasText(category.getName())) {
            throw new IllegalArgumentException("分类名称不能为空");
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        return articleCategoryMapper.insert(category) > 0;
    }

    @Override
    public boolean update(ArticleCategory category) {
        if (category == null || category.getId() == null) {
            return false;
        }
        return articleCategoryMapper.update(category) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return articleCategoryMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null) {
            return false;
        }
        return articleCategoryMapper.deleteById(id) > 0;
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        for (Long id : ids) {
            articleCategoryMapper.deleteById(id);
        }
        return true;
    }
}
