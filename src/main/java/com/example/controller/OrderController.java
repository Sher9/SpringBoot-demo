package com.example.controller;


import com.example.annotation.DistributedLock;
import com.example.dto.OrderDTO;
import com.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 事务成功接口 - 创建订单成功，库存减少
     * 请求参数放到body里面
     */
    @DistributedLock(keyPrefix = "order:success", keyIndex = 1, waitTime = 5, leaseTime = 30)
    @PostMapping("/create-success")
    public ResponseEntity<Map<String, Object>> createOrderWithSuccess(
            @Validated @RequestBody OrderDTO orderDTO) {

        Map<String, Object> result = new HashMap<>();
        try {
            Long orderId = orderService.createOrderWithTransactionSuccess(orderDTO.getUserId(), orderDTO.getProductId(), orderDTO.getCount(), orderDTO.getPrice());
            result.put("success", true);
            result.put("message", "事务成功：订单创建成功，库存已减少");
            result.put("orderId", orderId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 事务回滚接口 - 创建订单后回滚，订单被删除，库存被加回去
     */
    @DistributedLock(keyPrefix = "order:rollback", keyIndex = 1, waitTime = 5, leaseTime = 30)
    @PostMapping("/create-rollback")
    public ResponseEntity<Map<String, Object>> createOrderWithRollback(
            @Validated @RequestBody OrderDTO orderDTO) {

        Map<String, Object> result = new HashMap<>();
        try {
            String message = orderService.createOrderWithTransactionRollback(orderDTO.getUserId(), orderDTO.getProductId(), orderDTO.getCount(), orderDTO.getPrice());
            result.put("success", true);
            result.put("message", message);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "事务已回滚：" + e.getMessage());
            // 返回200状态码，但表示事务已回滚
            return ResponseEntity.ok(result);
        }
    }
}
