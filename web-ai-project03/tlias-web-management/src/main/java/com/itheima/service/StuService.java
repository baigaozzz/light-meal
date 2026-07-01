package com.itheima.service;


import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.pojo.Student;

import java.time.LocalDate;
import java.util.List;

public interface StuService {

    PageResult<Student> page(Integer page, Integer pageSize, String name, Integer clazzId, Integer degree, LocalDate begin, LocalDate end);

    Student findById(Integer id);

    void add(Student student);

    void update(Student student);

    void delete(List<Integer> id);

    void violationHandle(Integer id, Integer score);
}
