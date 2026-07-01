package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.StuMapper;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.pojo.Student;
import com.itheima.service.StuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StuServiceImpI implements StuService {
    @Autowired
    private StuMapper stuMapper;

    @Override
    public PageResult<Student> page(Integer page, Integer pageSize,
                                    String name, Integer clazzId, Integer degree,
                                    LocalDate begin, LocalDate end) {
        PageHelper.startPage(page,pageSize);
        List<Student> stuList = stuMapper.list(name, clazzId,degree, begin, end);
        Page<Student> p  = (Page<Student>)stuList;
        return new PageResult<Student>(p.getTotal(), p.getResult());

    }

    @Override
    public Student findById(Integer id) {
        return stuMapper.findById(id);
    }

    @Override
    public void add(Student student) {
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        stuMapper.insert(student);
    }
    @Override
    public void update(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        stuMapper.update(student);
    }

    @Override
    public void delete(List<Integer> id) {
        stuMapper.delete(id);
    }

    @Override
    public void violationHandle(Integer id, Integer score) {

        stuMapper.violationHandle(id, score);
    }
}
