package com.itheima.mapper;

import com.itheima.pojo.OrderItem;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface OrderItemMapper {

    @Select("SELECT * FROM order_item WHERE order_id = #{orderId}")
    List<OrderItem> selectByOrderId(Integer orderId);

    @Insert("INSERT INTO order_item(order_id, product_id, product_name, price, quantity) " +
            "VALUES(#{orderId}, #{productId}, #{productName}, #{price}, #{quantity})")
    void insert(OrderItem item);

    @Insert("<script>" +
            "INSERT INTO order_item(order_id, product_id, product_name, price, quantity) VALUES " +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.orderId}, #{item.productId}, #{item.productName}, #{item.price}, #{item.quantity})" +
            "</foreach>" +
            "</script>")
    void batchInsert(@Param("items") List<OrderItem> items);
}
