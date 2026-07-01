package com.itheima.mapper;

import com.itheima.pojo.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {

    List<User> selectPage(String name, String phone, Integer role);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User selectById(Integer id);

    @Insert("INSERT INTO user(username, password, name, gender, phone, address, role, create_time, update_time) " +
            "VALUES(#{username}, #{password}, #{name}, #{gender}, #{phone}, #{address}, #{role}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Update("UPDATE user SET name=#{name}, gender=#{gender}, phone=#{phone}, " +
            "address=#{address}, update_time=NOW() WHERE id=#{id}")
    void update(User user);

    void deleteByIds(@Param("ids") List<Integer> ids);

    @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
    User selectByUsernameAndPassword(@Param("username") String username, @Param("password") String password);

    @Update("UPDATE user SET name=#{name}, gender=#{gender}, phone=#{phone}, address=#{address}, update_time=NOW() WHERE id=#{id}")
    void updateProfile(User user);

    @Update("UPDATE user SET password=#{newPassword}, update_time=NOW() WHERE id=#{id} AND password=#{oldPassword}")
    int updatePassword(@Param("id") Integer id, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
}
