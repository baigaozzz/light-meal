package com.itheima.mapper;

import com.itheima.pojo.Category;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM category ORDER BY sort ASC, id ASC")
    List<Category> selectAll();

    @Select("SELECT * FROM category WHERE id = #{id}")
    Category selectById(Integer id);

    @Insert("INSERT INTO category(name, sort, create_time, update_time) VALUES(#{name}, #{sort}, NOW(), NOW())")
    void insert(Category category);

    @Update("UPDATE category SET name=#{name}, sort=#{sort}, update_time=NOW() WHERE id=#{id}")
    void update(Category category);

    @Delete("DELETE FROM category WHERE id=#{id}")
    void deleteById(Integer id);
}
