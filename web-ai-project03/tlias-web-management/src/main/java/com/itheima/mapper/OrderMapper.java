package com.itheima.mapper;

import com.itheima.pojo.Order;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface OrderMapper {

    List<Order> selectPage(String orderNo, Integer status, Integer pickupMethod);

    @Select("SELECT o.*, u.name AS user_name FROM `order` o LEFT JOIN user u ON o.user_id = u.id WHERE o.id = #{id}")
    Order selectById(Integer id);

    @Insert("INSERT INTO `order`(order_no, user_id, pickup_method, address, total_price, status, remark, create_time, update_time) " +
            "VALUES(#{orderNo}, #{userId}, #{pickupMethod}, #{address}, #{totalPrice}, #{status}, #{remark}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Order order);

    @Update("UPDATE `order` SET status=#{status}, update_time=NOW() WHERE id=#{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Select("SELECT o.*, u.name AS user_name FROM `order` o LEFT JOIN user u ON o.user_id = u.id WHERE o.user_id = #{userId} ORDER BY o.create_time DESC")
    List<Order> selectByUserId(@Param("userId") Integer userId);
}
