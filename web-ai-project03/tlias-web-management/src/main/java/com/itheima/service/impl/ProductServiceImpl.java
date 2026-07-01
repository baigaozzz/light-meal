package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.ProductMapper;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Product;
import com.itheima.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public PageResult<Product> page(String name, Integer categoryId, Integer status, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Product> rows = productMapper.selectPage(name, categoryId, status);
        Page<Product> p = (Page<Product>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public List<Product> list() {
        return productMapper.selectAll();
    }

    @Override
    public Product getById(Integer id) {
        return productMapper.selectById(id);
    }

    @Override
    public void add(Product product) {
        productMapper.insert(product);
    }

    @Override
    public void update(Product product) {
        productMapper.update(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Integer> ids) {
        productMapper.deleteByIds(ids);
    }
}
