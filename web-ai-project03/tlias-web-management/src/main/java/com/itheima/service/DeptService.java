package com.itheima.service;

import com.itheima.mapper.DeptMapper;
import com.itheima.pojo.Dept;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

public interface DeptService {
    public List<Dept> findAll();


    void deleteById(Integer id);

    void add(Dept dept);

    Dept getById(Integer id);

    void update(Dept dept);
}
