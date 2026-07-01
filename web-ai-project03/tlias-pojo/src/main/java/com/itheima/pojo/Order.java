package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Integer id;
    private String orderNo;
    private Integer userId;
    private String userName;          // transient, from JOIN
    private Integer pickupMethod;     // 1=自取 2=配送
    private String address;
    private BigDecimal totalPrice;
    private Integer status;           // 1待接单 2已接单 3已完成 4已取消
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrderItem> items;    // transient, order items
}
