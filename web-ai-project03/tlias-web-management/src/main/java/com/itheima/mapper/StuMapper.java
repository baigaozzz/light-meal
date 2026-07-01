package com.itheima.mapper;

import ch.qos.logback.core.spi.LogbackLock;
import com.itheima.pojo.Result;
import com.itheima.pojo.Student;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StuMapper {

    List<Student> list(String name, Integer clazzId, Integer degree, LocalDate begin, LocalDate end);

    @Select("select * from student where id = #{id}")
    Student findById(Integer id);

    @Insert("insert into student(name, no, gender, phone,id_card, is_college, address, degree, graduation_date,clazz_id, create_time, update_time) VALUES " +
            "(#{name},#{no},#{gender},#{phone},#{idCard},#{isCollege},#{address},#{degree},#{graduationDate},#{clazzId},#{createTime},#{updateTime})")
    void insert(Student student);

    void update(Student student);

    void delete(List<Integer> ids);

    @Update("update student set violation_score = violation_score + #{score} , violation_count=violation_count+1" +
            ", update_time = now() where id = #{id}")
    void violationHandle(Integer id, Integer score);

    @MapKey("name")
    List<Map> countStudentDegreeData();

    @Select("select c.name cname , count(s.id) scount from clazz c  " +
            "left join student s on s.clazz_id = c.id group by c.name order by count(s.id) desc ")
    List<Map<String, Object>> getStudentCount();
}
