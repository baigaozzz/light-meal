package com.itheima.service;

import com.itheima.pojo.*;
import java.util.Map;

public interface StudentService {
    PageResult<Product> pageProducts(String name, Integer categoryId, Integer page, Integer pageSize);
    Product getProductById(Integer id);
    Order createOrder(Order order, Integer userId);
    PageResult<Order> myOrders(Integer userId, Integer status, Integer page, Integer pageSize);
    Order getOrderDetail(Integer id, Integer userId);
    void cancelOrder(Integer id, Integer userId);
    void updateProfile(User user, Integer userId);
    void updatePassword(Integer userId, String oldPassword, String newPassword);
}
