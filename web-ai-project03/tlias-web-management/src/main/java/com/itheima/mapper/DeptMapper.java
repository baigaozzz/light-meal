package com.itheima.mapper;

import com.itheima.pojo.Dept;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper//当前这个接口会在运行的时候自动创建对象，对象会自动注入到spring IOC容器中 别的地方想用 就要依赖注入
public interface DeptMapper {


//    @Results(id = "deptResult", value = {
//            @Result(property = "createTime", column = "create_time"),
//            @Result(property = "updateTime", column = "update_time")
//    })//方式1，手动结果映射 封装数据

//    @Select("select id, name, create_time createTime, update_time updateTime from dept order by update_time desc")
      @Select("select id, name, create_time, update_time from dept order by update_time desc")
//    配置文件中 将create_time update_time 映射成 createTime updateTime
      List<Dept> findAll();

    @Delete("delete from dept where id=#{id}")
    void deleteById(Integer id);

    @Insert("insert into dept(name, create_time, update_time) values(#{name}, #{createTime}, #{updateTime})")
    void insert(Dept dept);

    @Select("select id, name, create_time, update_time from dept where id=#{id}")
    Dept getById(Integer id);

    @Update("update dept set name=#{name}, update_time=#{updateTime} where id=#{id}")
    void update(Dept dept);
}
