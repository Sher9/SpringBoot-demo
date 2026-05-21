package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.StockInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 库存 Mapper 接口
 */
@Mapper
public interface StockInfoMapper extends BaseMapper<StockInfo> {

    /**
     * 减少库存
     */
    @Update("UPDATE stock_info SET stock_count = stock_count - #{count}, available_count = available_count - #{count} WHERE product_id = #{productId} AND available_count >= #{count}")
    int decreaseStock(@Param("productId") Long productId, @Param("count") Integer count);

    /**
     * 增加库存
     */
    @Update("UPDATE stock_info SET stock_count = stock_count + #{count}, available_count = available_count + #{count} WHERE product_id = #{productId}")
    int increaseStock(@Param("productId") Long productId, @Param("count") Integer count);

    /**
     * 根据商品ID查询库存信息
     */
    StockInfo selectByProductId(Long productId);
}
