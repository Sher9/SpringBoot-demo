package com.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 库存实体类
 */
@Data
@TableName("stock_info")
public class StockInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    @TableId(type = IdType.AUTO)
    private Long stockId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 库存数量
     */
    private Integer stockCount;

    /**
     * 锁定数量
     */
    private Integer lockedCount;

    /**
     * 可用数量
     */
    private Integer availableCount;

    /**
     * 最小库存预警值
     */
    private Integer minStock;

    /**
     * 状态（0正常 1缺货）
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
