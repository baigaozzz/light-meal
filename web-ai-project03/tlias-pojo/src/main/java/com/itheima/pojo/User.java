package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private Integer gender;           // 1=男 2=女
    private String phone;
    private String address;
    private Integer role;             // 1=学生 2=管理员
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
