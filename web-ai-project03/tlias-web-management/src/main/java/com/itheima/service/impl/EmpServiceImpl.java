package com.itheima.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.mapper.EmpExprMapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.*;
import com.itheima.service.EmpLogService;
import com.itheima.service.EmpService;
import com.itheima.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;
    @Autowired
    private EmpLogService empLogService;
    //原始分页查询
    /*@Override
    public PageResult<Emp> page(Integer page, Integer pageSize) {
        long total = empMapper.count();

        Integer start = (page-1)*pageSize;
        List<Emp> rows = empMapper.list(start,pageSize);

        return new PageResult<Emp>(total, rows);
    }*/
    //使用MyBatisPlus的pagehelper分页查询
    /*    @Override
    public PageResult page(Integer page, Integer pageSize,
                                String name, Integer gender, LocalDate begin, LocalDate end) {
        //设置分页参数(PageHelper)PageHelper只能对紧随其后的第一个查询有效
        PageHelper.startPage(page,pageSize);
        //查询数据
        List<Emp> empList = empMapper.list(name, gender, begin, end);
        //解析结果，封装 Page为List的子类
        Page<Emp> p  = (Page<Emp>)empList;
        return new  PageResult<Emp>(p.getTotal(), p.getResult());
    }*/
    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        //设置分页参数(PageHelper)PageHelper只能对紧随其后的第一个查询有效
        PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());
        //查询数据
        List<Emp> empList = empMapper.list(empQueryParam);
        //解析结果，封装 Page为List的子类
        Page<Emp> p  = (Page<Emp>)empList;
        return new  PageResult<Emp>(p.getTotal(), p.getResult());
    }



    @Transactional(rollbackFor = {Exception.class})//默认情况下，只有出现RuntimeException(运行时异常)才会回滚事务。
    @Override
    public void save(Emp emp) throws Exception {
        try {
            //保存员工基本数据
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);

            //int a = 1/0;
            //保存员工工作经历
            List<EmpExpr> exprList = emp.getExprList();
            if (!CollectionUtils.isEmpty(exprList)) {

                exprList.forEach(empExpr -> {
                    empExpr.setEmpId(emp.getId());
                });
                empExprMapper.insertBatch(exprList);
            }
        } finally {
            //记录操作日志
            EmpLog empLog = new EmpLog(null,LocalDateTime.now(), "新增员工:"+emp);
            empLogService.insertLog(empLog);
        }

    }
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(List<Integer> ids) {
        empMapper.deleteByIds(ids);

        empExprMapper.deleteByEmpIds(ids);
    }

    @Override
    public Emp getInfo(Integer id) {

        return empMapper.getById(id);
    }
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void update(Emp emp) {
        emp.setUpdateTime(LocalDateTime.now());

        empMapper.updateById(emp);

        //接收的是对象，所以当引用之前创建的删除员工经历的方法（接收数据类型为集合）时，使用Arrays.asList()方法将emp对象中的id转换成集合
        empExprMapper.deleteByEmpIds(Arrays.asList(emp.getId()));

        //添加此员工新的工作经历
        List<EmpExpr> exprList = emp.getExprList();
        if (!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(empExpr -> empExpr.setEmpId(emp.getId()));
            empExprMapper.insertBatch(exprList);
        }//赋值员工的id

    }
    @Override
    public List<Emp> list() {
        return empMapper.findAll();
    }

    @Override
    public LoginInfo login(Emp emp) {
        Emp e = empMapper.selectUsernameAndPassword(emp);

        if(e != null){
            log.info("登录成功,员工信息：{}",e);
            //生成JWT令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            String jwt = JwtUtils.generateJwt(claims);
            JwtUtils.generateJwt(claims);

            return new LoginInfo(e.getId(), e.getUsername(), e.getName(), null, jwt);
        }

        return null;
    }
}















