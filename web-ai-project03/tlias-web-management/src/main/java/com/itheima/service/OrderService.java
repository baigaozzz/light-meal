package com.itheima.service;

import com.itheima.pojo.Order;
import com.itheima.pojo.PageResult;

public interface OrderService {
    PageResult<Order> page(String orderNo, Integer status, Integer pickupMethod, Integer page, Integer pageSize);
    Order getById(Integer id);
    void add(Order order);
    void updateStatus(Integer id, Integer status);
}
