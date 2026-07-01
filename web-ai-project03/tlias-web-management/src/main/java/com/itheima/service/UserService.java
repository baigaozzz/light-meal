package com.itheima.service;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.User;
import java.util.List;

public interface UserService {
    PageResult<User> page(String name, String phone, Integer role, Integer page, Integer pageSize);
    User getById(Integer id);
    void add(User user);
    void update(User user);
    void delete(List<Integer> ids);
    User login(String username, String password);
}
