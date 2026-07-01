package com.itheima.controller;

import com.itheima.pojo.Result;
import com.itheima.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    public Result dashboard() {
        return Result.success(statsService.dashboard());
    }

    @GetMapping("/orderCount")
    public Result orderCount() {
        return Result.success(statsService.orderCountByStatus());
    }

    @GetMapping("/salesByCategory")
    public Result salesByCategory() {
        return Result.success(statsService.salesByCategory());
    }

    @GetMapping("/topProducts")
    public Result topProducts(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statsService.topProducts(limit));
    }
}
