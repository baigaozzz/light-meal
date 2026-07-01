package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.ClazzMapper;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.ClazzQueryParam;
import com.itheima.pojo.EmpQueryParam;
import com.itheima.pojo.PageResult;
import com.itheima.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClazzServiceImpI implements ClazzService {

    @Autowired
    private ClazzMapper clazzMapper;

    @Override
    public PageResult<Clazz> page(ClazzQueryParam clazzQueryParam) {

        //设置分页参数(PageHelper)PageHelper只能对紧随其后的第一个查询有效
        PageHelper.startPage(clazzQueryParam.getPage(),clazzQueryParam.getPageSize());

        //查询数据
        List<Clazz> clazzList = clazzMapper.list(clazzQueryParam);

        //遍历结果集，根据时间计算班级状态
//        LocalDate now=LocalDate.now();
//        for (Clazz clazz : clazzList){
//            if (now.isAfter(clazz.getEndDate())){
//                clazz.setStatus("已结课");
//                // 当前时间 > 结课时间：已结课
//            }else if (now.isBefore(clazz.getBeginDate())) {
//                // 当前时间 < 开课时间：未开班
//                clazz.setStatus("未开班");
//            } else {
//                // 否则：在读中
//                clazz.setStatus("在读中");
//            }
//        }
        //解析结果，封装 Page为List的子类
        Page<Clazz> p  = (Page<Clazz>)clazzList;
        return new  PageResult(p.getTotal(), p.getResult());
    }

    @Override
    public List<Clazz> findAll() {
        return clazzMapper.findAll();
    }
    @Override
    public void save(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    @Override
    public void update(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.update(clazz);
    }
    @Override
    public Clazz getInfo(Integer id) {
        return clazzMapper.getInfo(id);
    }

    @Override
    public void delete(Integer id) {
        clazzMapper.detele(id);
    }
}
