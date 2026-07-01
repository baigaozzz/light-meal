package com.itheima.mapper;

import com.itheima.pojo.Product;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> selectPage(String name, Integer categoryId, Integer status);

    @Select("SELECT id, name FROM product WHERE status = 1 ORDER BY id")
    List<Product> selectAll();

    @Select("SELECT p.*, c.name AS category_name FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.id = #{id}")
    Product selectById(Integer id);

    @Insert("INSERT INTO product(name, category_id, price, stock, image, description, status, create_time, update_time) " +
            "VALUES(#{name}, #{categoryId}, #{price}, #{stock}, #{image}, #{description}, #{status}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Product product);

    @Update("UPDATE product SET name=#{name}, category_id=#{categoryId}, price=#{price}, stock=#{stock}, " +
            "image=#{image}, description=#{description}, status=#{status}, update_time=NOW() WHERE id=#{id}")
    void update(Product product);

    void deleteByIds(@Param("ids") List<Integer> ids);

    @Select("SELECT p.*, c.name AS category_name FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.status = 1 AND p.name LIKE CONCAT('%', #{name}, '%') AND (#{categoryId} IS NULL OR p.category_id = #{categoryId}) ORDER BY p.update_time DESC")
    List<Product> selectStudentPage(@Param("name") String name, @Param("categoryId") Integer categoryId);
}
