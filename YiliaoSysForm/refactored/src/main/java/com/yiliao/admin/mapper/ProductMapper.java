package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Product;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductMapper {

    Product selectById(@Param("id") Long id);

    List<Product> selectList(@Param("name") String name,
                               @Param("categoryId") Long categoryId,
                               @Param("status") Integer status);

    String selectCategoryNameById(@Param("categoryId") Long categoryId);

    int insert(Product product);

    int update(Product product);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
