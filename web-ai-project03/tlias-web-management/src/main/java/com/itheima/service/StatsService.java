package com.itheima.service;

import com.itheima.pojo.StatsResult;
import java.util.List;
import java.util.Map;

public interface StatsService {
    List<StatsResult> orderCountByStatus();
    List<StatsResult> salesByCategory();
    List<StatsResult> topProducts(Integer limit);
    Map<String, Object> dashboard();
}
