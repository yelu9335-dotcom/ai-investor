package com.investor.controller;

import com.investor.common.Result;
import com.investor.entity.po.Stock;
import com.investor.entity.po.User;
import com.investor.service.RankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/rank")
public class RankController {
    private final RankService rankService;

    @GetMapping("/stock")
    public Result<List<Stock>> stockList() {
        return Result.success(rankService.rankStocks());
    }

    @GetMapping("/user")
    public Result<List<User>> userList() {
        return Result.success(rankService.rankUsers());
    }
}
