package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.ArticleCategory;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleCategoryMapper {

    ArticleCategory selectById(@Param("id") Long id);

    List<ArticleCategory> selectList(@Param("name") String name, @Param("status") Integer status);

    int insert(ArticleCategory category);

    int update(ArticleCategory category);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
