package com.itheima.controller;

import com.itheima.pojo.PageResult;
import com.itheima.pojo.Result;
import com.itheima.pojo.Student;
import com.itheima.service.StuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequestMapping("/students")
@RestController
public class StuController {
    @Autowired
    private StuService stuService;

    @GetMapping
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       String name, Integer clazzId,Integer degree,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end){
        PageResult<Student> pageResult = stuService.page(page,pageSize,name,clazzId,degree,begin,end);
        return Result.success(pageResult);
    }
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        Student student = stuService.findById(id);
        return Result.success(student);
    }
    @PostMapping
    public Result add(@RequestBody Student student){
        stuService.add(student);
        return Result.success();
    }
    @PutMapping
    public Result update(@RequestBody Student student){
        stuService.update(student);
        return Result.success();
    }
     @DeleteMapping("/{id}")
    public Result delete(@PathVariable List<Integer> id){
        stuService.delete(id);
        return Result.success();
    }
    @PutMapping("/violation/{id}/{score}")
    public Result violationHandle(@PathVariable Integer id,@PathVariable Integer score){
        stuService.violationHandle(id,score);
        return Result.success();
    }
}
