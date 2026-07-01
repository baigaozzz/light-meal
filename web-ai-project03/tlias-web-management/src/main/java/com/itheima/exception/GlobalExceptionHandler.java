package com.itheima.exception;

import com.itheima.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler
    public Result handleException(Exception e){
        log.error("服务器发生异常:{}",e);

        return Result.error("服务器发生异常");
    }
    /**
     * 处理数据重复异常
     * 此时有两个抛出异常的方法，优先抛出子类,根据继承关系从下往上匹配
     */
    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e){
        log.error("服务器发生异常:{}",e);
        String message = e.getMessage();
        int i = message.indexOf("Duplicate entry");//找到关键字"Duplicate entry"，来获取手机号
        String errMSg = message.substring(i);
        String[] arr = errMSg.split(" ");//将"Duplicate entry 手机号"存贮起来并用空格分隔开
        return Result.error(arr[2]+"已存在");
    }
}
