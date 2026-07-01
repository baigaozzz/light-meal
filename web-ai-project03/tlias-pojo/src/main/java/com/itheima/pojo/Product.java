package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Integer id;
    private String name;
    private Integer categoryId;
    private String categoryName;      // transient, populated by JOIN query
    private BigDecimal price;
    private Integer stock;
    private String image;
    private String description;
    private Integer status;           // 1=上架 0=下架
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
