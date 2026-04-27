package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.ProductCategory;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductCategoryMapper {

    ProductCategory selectById(@Param("id") Long id);

    List<ProductCategory> selectList(@Param("name") String name,
                                       @Param("status") Integer status);

    List<ProductCategory> selectByParentId(@Param("parentId") Long parentId);

    List<ProductCategory> selectAll();

    int insert(ProductCategory productCategory);

    int update(ProductCategory productCategory);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    int countChildrenByParentId(@Param("parentId") Long parentId);

    int countByNameAndParentId(@Param("name") String name,
                                 @Param("parentId") Long parentId,
                                 @Param("excludeId") Long excludeId);
}
