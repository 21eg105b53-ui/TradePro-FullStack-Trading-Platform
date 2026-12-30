package com.tradepro.market;
import java.math.BigDecimal; import java.time.Instant; import java.util.*;
public interface MarketDataProvider {
 record Quote(String symbol, BigDecimal price, BigDecimal changePercent, Instant asOf, String source, boolean delayed) {}
 List<Quote> quotes(List<String> symbols);
}
