package com.itheima.controller;


import com.itheima.anno.Log;
import com.itheima.pojo.Dept;
import com.itheima.pojo.Result;
import com.itheima.service.DeptService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RequestMapping("/depts")

/**
 * 默认bean是单例的 - singleton
 * 默认项目启动时创建的，创建完毕将该bean存入IOC容器
 *
 * 对象不保存数据，无状态的bean，作用域设置为单例bean -> singleton
 *
 */
//@Lazy //延迟初始化 ————> 延迟到第一次使用时，再来创建bean
//@Scope("prototype")     //多例
@RestController//此bean对象只存在一个实例
public class DeptController {
/*    private List<Dept> list;
    public void setList(List<Dept> listzz) {
        list = listzz.stream().toList();
    }            示例，有状态的bean    */
    public DeptController() {
        System.out.println("创建了DeptController对象");
    }

    @Autowired
    private DeptService deptService;

    //@RequestMapping(value = "/depts",method = RequestMethod.GET)
    //1.请求路径 2.限定请求方式为get 3.RequestMethod是一个method枚举类
    //2.1 spring中 @RequestMapping的衍生注解 @GetMapping("/dept") 还有post delete等
    @GetMapping
    public Result list(){
        log.info("查询全部的部门数据");
        List<Dept> DeptList = deptService.findAll();
        return Result.success(DeptList);
    }
//    @DeleteMapping("/depts")
//    public Result delete(HttpServletRequest request){
//        String idStr = request.getParameter("id");//所有参数为字符串
//        int id = Integer.parseInt(idStr);
//        System.out.println("根据id删除部门"+id);
//        return Result.success();
//
//    }

    @Log
    @DeleteMapping//("/depts")
    public Result delete(Integer id){
        //如果请求参数名与形参变量名相同，直接定义方法形参即可接收。（省略@RequestParam
        //public Result delete(@RequestParam(value = "id",required = false) Integer deptId){
        //接收前端传递来的参数id 将此id传给方法形参deptId，
        // @RequestParam注解required属性默认为true，代表该参数必须传递 如果不传递将报错 如果参数可选，可以将属性设置为false。
        log.info("根据id删除部门"+id);
        deptService.deleteById(id);//给service层传递参数
        return Result.success();

    }
    @Log
    @PostMapping//("/depts")
    public Result add(@RequestBody Dept dept){
        //Dept中的属性名，要与请求的json格式的键的名字一致
        log.info("添加部门"+dept);
        deptService.add(dept);
        return Result.success();
    }
    @GetMapping("/{id}")//路径参数
    public Result getById(@PathVariable Integer id){
    //public Result getInfo(@PathVariable("id") Integer Deptid){
        //将路径参数绑定给方法形参Deptid
        Dept dept = deptService.getById(id);//查询需要返回值，用dept对象接收
        log.info("查询id为"+id+"的部门");
        return Result.success(dept);
    }
    @Log
    @PutMapping//("/depts")
    public Result update(@RequestBody Dept dept) {
        log.info("修改部门" + dept);
        deptService.update(dept);
        return Result.success();
    }

}
