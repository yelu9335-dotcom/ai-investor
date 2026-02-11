package com.investor.service;

import com.investor.entity.dto.TradeDTO;

public interface TradeService {
     void buyTrades(TradeDTO tradeDTO, Long userId) throws InterruptedException;

     void sellTrades(TradeDTO tradeDTO, Long userId) throws InterruptedException;
}
