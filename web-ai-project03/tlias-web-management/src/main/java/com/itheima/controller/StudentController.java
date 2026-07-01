package com.itheima.controller;

import com.itheima.pojo.*;
import com.itheima.service.StudentService;
import com.itheima.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/products")
    public Result page(String name, Integer categoryId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(studentService.pageProducts(name, categoryId, page, pageSize));
    }

    @GetMapping("/products/{id}")
    public Result getProduct(@PathVariable Integer id) {
        return Result.success(studentService.getProductById(id));
    }

    @PostMapping("/orders")
    public Result create(@RequestBody Order order) {
        return Result.success(studentService.createOrder(order, CurrentHolder.getCurrentId()));
    }

    @GetMapping("/orders")
    public Result myOrders(Integer status,
                           @RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(studentService.myOrders(CurrentHolder.getCurrentId(), status, page, pageSize));
    }

    @GetMapping("/orders/{id}")
    public Result detail(@PathVariable Integer id) {
        return Result.success(studentService.getOrderDetail(id, CurrentHolder.getCurrentId()));
    }

    @PutMapping("/orders/{id}/cancel")
    public Result cancel(@PathVariable Integer id) {
        studentService.cancelOrder(id, CurrentHolder.getCurrentId());
        return Result.success();
    }

    @PutMapping("/profile")
    public Result updateProfile(@RequestBody User user) {
        studentService.updateProfile(user, CurrentHolder.getCurrentId());
        return Result.success();
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> body) {
        studentService.updatePassword(CurrentHolder.getCurrentId(),
            body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }
}
