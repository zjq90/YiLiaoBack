package com.yiliao.admin.mapper;

import com.yiliao.admin.entity.Promotion;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionMapper {

    Promotion selectById(@Param("id") Long id);

    List<Promotion> selectList(@Param("name") String name,
                                 @Param("type") Integer type,
                                 @Param("status") Integer status);

    int insert(Promotion promotion);

    int update(Promotion promotion);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    int countActivePromotionByProductId(@Param("productId") Long productId,
                                          @Param("type") Integer type,
                                          @Param("excludeId") Long excludeId);
}
