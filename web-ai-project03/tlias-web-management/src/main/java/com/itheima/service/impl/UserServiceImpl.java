package com.itheima.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public PageResult<User> page(String name, String phone, Integer role, Integer page, Integer pageSize) {
        PageHelper.startPage(page, pageSize);
        List<User> rows = userMapper.selectPage(name, phone, role);
        Page<User> p = (Page<User>) rows;
        return new PageResult<>(p.getTotal(), p.getResult());
    }

    @Override
    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public void add(User user) {
        userMapper.insert(user);
    }

    @Override
    public void update(User user) {
        userMapper.update(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Integer> ids) {
        userMapper.deleteByIds(ids);
    }

    @Override
    public User login(String username, String password) {
        return userMapper.selectByUsernameAndPassword(username, password);
    }
}
