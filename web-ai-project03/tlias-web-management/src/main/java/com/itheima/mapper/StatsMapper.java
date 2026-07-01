package com.itheima.mapper;

import com.itheima.pojo.StatsResult;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface StatsMapper {

    List<StatsResult> countByStatus();

    List<StatsResult> salesByCategory();

    List<StatsResult> topProducts(Integer limit);
}
