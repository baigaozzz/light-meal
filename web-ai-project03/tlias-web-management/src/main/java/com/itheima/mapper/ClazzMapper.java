package com.itheima.mapper;

import com.itheima.pojo.*;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ClazzMapper {


    //@Select("select c.*,e.name masterName from clazz as c left join emp as e on c.master_id=e.id")
    //select e.*,d.name deptName from emp as e left join dept as d on e.dept_id = d.id
    public List<Clazz> list(ClazzQueryParam clazzQueryParam);

    @Select("select * from clazz")
    public List<Clazz> findAll();

    @Insert("insert into clazz VALUES (null,#{name},#{room},#{beginDate},#{endDate},#{masterId}, #{subject},#{createTime},#{updateTime})")
    void insert(Clazz clazz);


    void update(Clazz clazz);

    @Select("select * from clazz where id=#{id}")
    Clazz getInfo(Integer id);

    @Delete("delete from clazz where id=#{id}")
    void detele(Integer id);


}
