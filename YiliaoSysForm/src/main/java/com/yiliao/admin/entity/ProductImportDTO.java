package com.yiliao.admin.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ProductImportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ExcelProperty("商品名称")
    private String name;

    @ExcelProperty("分类名称")
    private String categoryName;

    @ExcelProperty("商品价格")
    private BigDecimal price;

    @ExcelProperty("原价")
    private BigDecimal originalPrice;

    @ExcelProperty("库存")
    private Integer stock;

    @ExcelProperty("商品描述")
    private String description;

    @ExcelProperty("单位")
    private String unit;
}
