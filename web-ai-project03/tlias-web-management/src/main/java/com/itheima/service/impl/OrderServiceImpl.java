package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.OrderMapper;
import com.itheima.mapper.OrderItemMapper;
import com.itheima.pojo.Order;
import com.itheima.pojo.OrderItem;
import com.itheima.pojo.PageResult;
import com.itheima.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Override
    public PageResult<Order> page(String orderNo, Integer status, Integer pickupMethod, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Order> rows = orderMapper.selectPage(orderNo, status, pickupMethod);
        Page<Order> p = (Page<Order>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Order getById(Integer id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Order order) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
        order.setOrderNo("LM" + timestamp + random);
        order.setStatus(1);
        orderMapper.insert(order);
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            order.getItems().forEach(item -> item.setOrderId(order.getId()));
            orderItemMapper.batchInsert(order.getItems());
        }
    }

    @Override
    public void updateStatus(Integer id, Integer status) {
        orderMapper.updateStatus(id, status);
    }
}
