package com.example.service;

import java.math.BigDecimal;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单（事务成功场景）
     * 订单创建成功，库存减少
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param count     数量
     * @param price     单价
     * @return 订单ID
     */
    Long createOrderWithTransactionSuccess(Long userId, Long productId, Integer count, BigDecimal price);

    /**
     * 创建订单后回滚（事务回滚场景）
     * 订单被删除，库存被加回去
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param count     数量
     * @param price     单价
     * @return 操作结果
     */
    String createOrderWithTransactionRollback(Long userId, Long productId, Integer count, BigDecimal price);
}
