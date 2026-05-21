package com.example.service.impl;

import com.example.entity.OrderInfo;
import com.example.entity.StockInfo;
import com.example.mapper.OrderInfoMapper;
import com.example.mapper.StockInfoMapper;
import com.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private StockInfoMapper stockInfoMapper;

    /**
     * 创建订单（事务成功场景）
     * 订单创建成功，库存减少
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrderWithTransactionSuccess(Long userId, Long productId, Integer count, BigDecimal price) {
        // 根据productId查询库存信息，不是根据id
        StockInfo stock = stockInfoMapper.selectByProductId(productId);
        if (stock == null) {
            throw new RuntimeException("商品不存在");
        }

        // 检查库存是否足够
        if (stock.getAvailableCount() < count) {
            throw new RuntimeException("库存不足");
        }

        // 生成订单号
        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 32);

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setProductId(productId);
        order.setProductName(stock.getProductName());
        order.setCount(count);
        order.setPrice(price);
        order.setTotalAmount(price.multiply(BigDecimal.valueOf(count)));
        order.setStatus(0); // 0-待支付
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 插入订单
        orderInfoMapper.insert(order);

        // 减少库存
        int updateCount = stockInfoMapper.decreaseStock(productId, count);
        if (updateCount == 0) {
            throw new RuntimeException("库存扣减失败");
        }

        return order.getOrderId();
    }

    /**
     * 创建订单后回滚（事务回滚场景）
     * 订单被删除，库存被加回去
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrderWithTransactionRollback(Long userId, Long productId, Integer count, BigDecimal price) {
        // 根据productId查询库存信息
        StockInfo stock = stockInfoMapper.selectByProductId(productId);
        if (stock == null) {
            throw new RuntimeException("商品不存在");
        }

        // 检查库存是否足够
        if (stock.getAvailableCount() < count) {
            throw new RuntimeException("库存不足");
        }

        // 生成订单号
        String orderNo = UUID.randomUUID().toString().replace("-", "").substring(0, 32);

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setProductId(productId);
        order.setProductName(stock.getProductName());
        order.setCount(count);
        order.setPrice(price);
        order.setTotalAmount(price.multiply(BigDecimal.valueOf(count)));
        order.setStatus(0); // 0-待支付
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 插入订单
        orderInfoMapper.insert(order);

        // 减少库存
        stockInfoMapper.decreaseStock(productId, count);

        // 模拟业务异常，触发事务回滚
        // 订单被删除，库存被加回去
        throw new RuntimeException("模拟业务异常，触发事务回滚 - 订单已删除，库存已恢复");
    }
}
