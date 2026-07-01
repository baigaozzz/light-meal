package com.itheima.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsResult {
    private String name;            // 统计维度名称
    private Long count;             // 数量
    private BigDecimal amount;      // 金额(销售额统计用)
}
