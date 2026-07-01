package com.itheima.service;

import com.itheima.pojo.*;

import java.time.LocalDate;
import java.util.List;

public interface ClazzService {

    PageResult page(ClazzQueryParam clazzQueryParam);


    List<Clazz> findAll();


    void save(Clazz clazz);

    void update(Clazz clazz);

    Clazz getInfo(Integer id);

    void delete(Integer id);
}
