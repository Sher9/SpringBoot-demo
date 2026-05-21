package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 订单 Mapper 接口
 */
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

    /**
     * 删除订单（逻辑删除）
     */
    @Update("UPDATE order_info SET deleted = 1 WHERE order_id = #{orderId}")
    int deleteOrder(@Param("orderId") Long orderId);
}
