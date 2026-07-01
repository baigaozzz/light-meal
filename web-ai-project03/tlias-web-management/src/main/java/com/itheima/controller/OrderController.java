package com.itheima.controller;

import com.itheima.pojo.Order;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result page(String orderNo, Integer status, Integer pickupMethod,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Order> result = orderService.page(orderNo, status, pickupMethod, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(orderService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Order order) {
        orderService.add(order);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> body) {
        orderService.updateStatus(id, body.get("status"));
        return Result.success();
    }
}
