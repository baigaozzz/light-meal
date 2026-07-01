package com.itheima.controller;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import com.itheima.pojo.Result;
import com.itheima.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result page(String name, Integer categoryId, Integer status,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<Product> result = productService.page(name, categoryId, status, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result list() {
        List<Product> list = productService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(productService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Product product) {
        productService.add(product);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody Product product) {
        productService.update(product);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) {
        productService.delete(ids);
        return Result.success();
    }
}
