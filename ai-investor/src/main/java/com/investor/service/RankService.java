package com.investor.service;

import com.investor.entity.po.Stock;
import com.investor.entity.po.User;

import java.util.List;

public interface RankService {

    List<Stock> rankStocks();

    List<User> rankUsers();
}
