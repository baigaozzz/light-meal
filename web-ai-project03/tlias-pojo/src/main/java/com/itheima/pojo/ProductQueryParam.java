package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String name;
    private Integer categoryId;
    private Integer status;
}
