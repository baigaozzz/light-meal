package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderQueryParam {
    private Integer page = 1;
    private Integer pageSize = 10;
    private String orderNo;
    private Integer status;
    private Integer pickupMethod;
}
