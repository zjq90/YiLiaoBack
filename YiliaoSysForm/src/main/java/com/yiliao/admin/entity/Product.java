package com.yiliao.admin.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelIgnore
    @TableId(type = IdType.AUTO)
    private Long id;

    @ExcelProperty("商品名称")
    private String name;

    @ExcelIgnore
    private Long categoryId;

    @ExcelProperty("商品价格")
    private BigDecimal price;

    @ExcelProperty("原价")
    private BigDecimal originalPrice;

    @ExcelProperty("库存")
    private Integer stock;

    @ExcelIgnore
    private Integer sales;

    @ExcelIgnore
    private String image;

    @ExcelIgnore
    private String images;

    @ExcelProperty("商品描述")
    private String description;

    @ExcelProperty("单位")
    private String unit;

    @ExcelIgnore
    private Integer status;

    @ExcelIgnore
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @ExcelIgnore
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @ExcelIgnore
    @TableLogic
    private Integer deleted;

    @ExcelIgnore
    @TableField(exist = false)
    private String categoryName;
}
