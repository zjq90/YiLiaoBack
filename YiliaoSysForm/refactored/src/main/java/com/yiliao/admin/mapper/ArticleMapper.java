package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Article;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleMapper {

    Article selectById(@Param("id") Long id);

    List<Article> selectList(@Param("title") String title,
                               @Param("categoryId") Long categoryId,
                               @Param("status") Integer status,
                               @Param("isTop") Integer isTop,
                               @Param("isHot") Integer isHot);

    int insert(Article article);

    int update(Article article);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
