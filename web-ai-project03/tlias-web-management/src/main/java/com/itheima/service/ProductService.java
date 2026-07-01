package com.itheima.service;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import java.util.List;

public interface ProductService {
    PageResult<Product> page(String name, Integer categoryId, Integer status, Integer page, Integer pageSize);
    List<Product> list();
    Product getById(Integer id);
    void add(Product product);
    void update(Product product);
    void delete(List<Integer> ids);
}
