package com.investor.config;

import com.investor.entity.dto.TradeDTO;
import com.investor.entity.po.Holding;
import com.investor.entity.po.Stock;
import com.investor.service.IHoldingService;
import com.investor.service.IStockService;
import com.investor.service.TradeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 股票相关工具函数
 * Spring AI 会自动扫描带 @Description 的 Bean 作为工具使用
 */
@RequiredArgsConstructor
@Component
public class StockTools {
    private final IStockService stockService;
    private final TradeService tradeService;
    private final IHoldingService holdingService;
    private final com.investor.websocket.MarketWebSocketHandler webSocketHandler;

    @Tool(description = "根据股票的名称查询股票实时行情，支持模糊匹配，如输入'茅台'可查询贵州茅台")
    public String getStockByName(@ToolParam(description = "股票名称，如：茅台、腾讯、比亚迪") String name) {
        List<Stock> stocks = stockService.lambdaQuery().like(Stock::getName, name).list();
        if (stocks == null || stocks.isEmpty()) {
            return "未找到名称包含 '" + name + "' 的股票，请检查是否输入正确或尝试其他关键字。";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stocks.size(); i++) {
            Stock s = stocks.get(i);
            sb.append(i + 1).append(". 股票名称: ").append(s.getName())
                    .append("，代码: ").append(s.getCode())
                    .append("，当前价格: ¥").append(s.getCurrentPrice())
                    .append("，涨跌幅: ").append(s.getChangePercent()).append("%\n");
        }
        return sb.toString();
    }

    @Tool(description = "根据股票代码查询股票实时行情，支持模糊匹配，如输入'600'可查询所有以600开头的沪市股票")
    public String getStockByCode(@ToolParam(description = "股票代码，如：600519、000001") String code) {
        List<Stock> stocks = stockService.lambdaQuery().like(Stock::getCode, code).list();
        if (stocks == null || stocks.isEmpty()) {
            return "未找到代码包含 '" + code + "' 的股票，请检查是否输入正确。";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stocks.size(); i++) {
            Stock s = stocks.get(i);
            sb.append(i + 1).append(". 股票名称: ").append(s.getName())
                    .append("，代码: ").append(s.getCode())
                    .append("，当前价格: ").append(s.getCurrentPrice())
                    .append("，涨跌幅: ").append(s.getChangePercent()).append("%\n");
        }
        return sb.toString();
    }

    @Tool(description = "查询所有股票")
    public List<Stock> getAllStocks() {
        return stockService.lambdaQuery().list();
    }

    @Tool(description = "获取当前市场表现最强劲、涨幅前10名的股票推荐列表。适用于用户询问“推荐股票”、“今天什么股票好”、“有哪些潜力股”等场景。")
    public String recommendStocks() {
        List<Stock> allStocks = stockService.list();
        List<Stock> list = allStocks.stream()
                .sorted((s1, s2) -> s2.getChangePercent().compareTo(s1.getChangePercent()))
                .limit(10)
                .collect(Collectors.toList());

        if (list.isEmpty()) {
            return "当前市场暂无股票数据。";
        }
        StringBuilder sb = new StringBuilder("根据当前市场行情，为您推荐涨幅靠前的 10 只潜力股票：\n\n");
        for (int i = 0; i < list.size(); i++) {
            Stock stock = list.get(i);
            sb.append(i + 1).append(". ")
                    .append("**").append(stock.getName()).append("** (").append(stock.getCode()).append(")\n")
                    .append("   - 当前价格: ¥").append(stock.getCurrentPrice())
                    .append("\n   - 今日涨跌: ").append(stock.getChangePercent().setScale(2, RoundingMode.HALF_UP))
                    .append("%\n\n");
        }
        return sb.toString();
    }

    @Tool(description = "执行股票买入操作。如果用户已确认交易意图（如说‘买入’、‘确认’），可直接调用。")
    public String buyStockByName(
            @ToolParam(description = "股票代码或名称。必须是纯净字符串，例如：'600519' 或 '贵州茅台'。") String codeorName,
            @ToolParam(description = "买入数量（整数）") Integer quantity,
            @ToolParam(description = "用户唯一标识ID") Long userId,
            @ToolParam(description = "预期成交价。请传入上下文中展示给用户的实时价格，用于防滑点校验。") BigDecimal expectedPrice)
            throws InterruptedException {

        Stock stock = stockService.lambdaQuery().eq(Stock::getCode, codeorName).one();
        if (stock == null) {
            stock = stockService.lambdaQuery().eq(Stock::getName, codeorName).one();
        }
        if (stock == null) {
            return "没有此股票的信息";
        }
        BigDecimal max = stock.getCurrentPrice().multiply(new BigDecimal("0.02"));
        BigDecimal diff = expectedPrice.subtract(stock.getCurrentPrice()).abs();
        if (diff.compareTo(max) > 0) {
            return "买入失败，原因：价格已变动，请重新查询";
        }
        TradeDTO tradeDTO = new TradeDTO();
        tradeDTO.setCode(stock.getCode());
        tradeDTO.setQuantity(quantity);
        try {
            tradeService.buyTrades(tradeDTO, userId);
            // 交易成功，广播 WebSocket 消息通知前端刷新
            webSocketHandler.broadcast("{\"type\": \"TRADE_SUCCESS\", \"userId\": " + userId + "}");
            return String.format("买入成功，买入%s数量：%d", stock.getName(), quantity);
        } catch (Exception e) {
            e.printStackTrace();
            return "买入失败，原因：" + e.getMessage();
        }
    }

    @Tool(description = "执行股票卖出操作。如果用户已确认交易意图，可直接调用。")
    public String sellStockByName(
            @ToolParam(description = "股票代码或名称。必须是纯净字符串") String codeorName,
            @ToolParam(description = "卖出数量（整数）") Integer quantity,
            @ToolParam(description = "用户唯一标识ID") Long userId,
            @ToolParam(description = "预期成交价。请传入上下文中展示给用户的实时价格，用于防滑点校验。") BigDecimal expectedPrice)
            throws InterruptedException {
        Stock stock = stockService.lambdaQuery().eq(Stock::getCode, codeorName).one();
        if (stock == null) {
            stock = stockService.lambdaQuery().eq(Stock::getName, codeorName).one();
        }
        if (stock == null) {
            return "没有此股票的信息";
        }
        BigDecimal max = stock.getCurrentPrice().multiply(new BigDecimal("0.02"));
        BigDecimal diff = expectedPrice.subtract(stock.getCurrentPrice()).abs();
        if (diff.compareTo(max) > 0) {
            return "卖出失败，原因：价格已变动，请重新查询";
        }
        TradeDTO tradeDTO = new TradeDTO();
        tradeDTO.setCode(stock.getCode());
        tradeDTO.setQuantity(quantity);
        tradeService.sellTrades(tradeDTO, userId);
        // 交易成功，广播 WebSocket 消息通知前端刷新
        webSocketHandler.broadcast("{\"type\": \"TRADE_SUCCESS\", \"userId\": " + userId + "}");
        return String.format("卖出成功，卖出%s数量：%d", stock.getName(), quantity);

    }

    @Tool(description = "查询用户持仓")
    public String getUserHoldings(@ToolParam(description = "当前用户的ID") Long userId) {

        List<Holding> holdingList = holdingService.lambdaQuery().eq(Holding::getUserId, userId).list();
        if (holdingList == null || holdingList.isEmpty()) {
            return "没有持仓";
        }
        StringBuilder sb = new StringBuilder();
        for (Holding holding : holdingList) {
            Stock stock = stockService.lambdaQuery().eq(Stock::getCode, holding.getStockCode()).one();
            sb.append(String.format("股票名称： %s 股票 持有数量：%d 平均成本价格 %s \n", stock.getName(), holding.getQuantity(),
                    holding.getAvgCost()));
        }
        return sb.toString();

    }

}
