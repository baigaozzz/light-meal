package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.*;
import com.itheima.pojo.*;
import com.itheima.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private UserMapper userMapper;

    @Override
    public PageResult<Product> pageProducts(String name, Integer categoryId, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Product> rows = productMapper.selectStudentPage(
            name == null ? "" : name, categoryId);
        Page<Product> p = (Page<Product>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Product getProductById(Integer id) {
        return productMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Order order, Integer userId) {
        order.setUserId(userId);
        order.setOrderNo("LM" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase());
        order.setStatus(1);

        // 后端重算总价
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null || p.getStatus() != 1) throw new RuntimeException("商品不存在或已下架");
            item.setProductName(p.getName());
            item.setPrice(p.getPrice());
            item.setOrderId(order.getId());
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            // 扣库存
            if (p.getStock() != null && p.getStock() > 0) {
                if (p.getStock() < item.getQuantity()) throw new RuntimeException(p.getName() + " 库存不足");
                p.setStock(p.getStock() - item.getQuantity());
                productMapper.update(p);
            }
        }
        order.setTotalPrice(total);
        orderMapper.insert(order);
        order.getItems().forEach(i -> i.setOrderId(order.getId()));
        orderItemMapper.batchInsert(order.getItems());
        return order;
    }

    @Override
    public PageResult<Order> myOrders(Integer userId, Integer status, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Order> rows = orderMapper.selectByUserId(userId);
        if (status != null) rows.removeIf(o -> !o.getStatus().equals(status));
        Page<Order> p = (Page<Order>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public Order getOrderDetail(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        order.setItems(orderItemMapper.selectByOrderId(id));
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Integer id, Integer userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId))
            throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1)
            throw new RuntimeException("仅待接单状态可取消");
        orderMapper.updateStatus(id, 4);
        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectByOrderId(id);
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null && p.getStock() != null && p.getStock() >= 0) {
                p.setStock(p.getStock() + item.getQuantity());
                productMapper.update(p);
            }
        }
    }

    @Override
    public void updateProfile(User user, Integer userId) {
        user.setId(userId);
        userMapper.updateProfile(user);
    }

    @Override
    public void updatePassword(Integer userId, String oldPassword, String newPassword) {
        int rows = userMapper.updatePassword(userId, oldPassword, newPassword);
        if (rows == 0) throw new RuntimeException("原密码错误");
    }
}
