package com.itheima.controller;

import com.itheima.pojo.*;
import com.itheima.service.ClazzService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/clazzs")
@RestController
public class ClazzController {
    @Autowired
    private ClazzService clazzService;

/*    @GetMapping
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       String name,Integer id,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end){
        log.info("分页查询,参数:{},{},{},{},{},{}",page,pageSize,name,id,begin,end);
        PageResult<Clazz> pageResult = clazzService.page(page,pageSize,name,id,begin,end);
        return Result.success(pageResult);
    }*/
    @GetMapping
    public Result page(ClazzQueryParam clazzQueryParam){
        log.info("分页查询,参数:{}",clazzQueryParam);
        PageResult<Clazz> pageResult = clazzService.page(clazzQueryParam);
        return Result.success(pageResult);
    }
    @GetMapping("/list")
    public Result listname(){
        log.info("查询教师姓名");
        List<Clazz> clazzList = clazzService.findAll();
        return Result.success(clazzList);
    }
    @PostMapping
    public Result save(@RequestBody Clazz clazz){
        //Clazz中的属性名，要与请求的json格式的键的名字一致
        log.info("添加班级"+clazz);
        clazzService.save(clazz);
        return Result.success();
    }
    @PutMapping
    public Result update(@RequestBody Clazz clazz) {
        log.info("修改班级" + clazz);
        clazzService.update(clazz);
        return Result.success();
    }
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        log.info("查询班级id为:{}"+id);
        Clazz clazz = clazzService.getInfo(id);
        return Result.success(clazz);
    }
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id){
        log.info("删除班级id为:{}"+id);
        clazzService.delete(id);
        return Result.success();
    }
}


