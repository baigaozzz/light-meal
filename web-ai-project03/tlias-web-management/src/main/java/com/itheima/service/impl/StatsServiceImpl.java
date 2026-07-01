package com.itheima.service.impl;

import com.itheima.mapper.StatsMapper;
import com.itheima.pojo.StatsResult;
import com.itheima.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Override
    public List<StatsResult> orderCountByStatus() {
        return statsMapper.countByStatus();
    }

    @Override
    public List<StatsResult> salesByCategory() {
        return statsMapper.salesByCategory();
    }

    @Override
    public List<StatsResult> topProducts(Integer limit) {
        return statsMapper.topProducts(limit);
    }

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("orderCountByStatus", statsMapper.countByStatus());
        result.put("salesByCategory", statsMapper.salesByCategory());
        result.put("topProducts", statsMapper.topProducts(10));
        return result;
    }
}
