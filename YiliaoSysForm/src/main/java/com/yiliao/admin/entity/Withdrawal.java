package com.yiliao.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("withdrawal")
public class Withdrawal implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long customerId;

    private String orderNo;

    private BigDecimal amount;

    private String bankName;

    private String bankAccount;

    private String accountName;

    private Integer status;

    private String rejectReason;

    private LocalDateTime auditTime;

    private Long auditAdminId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String customerPhone;

    @TableField(exist = false)
    private String customerNickname;

    @TableField(exist = false)
    private String auditAdminName;

    @TableField(exist = false)
    private String statusName;
}
