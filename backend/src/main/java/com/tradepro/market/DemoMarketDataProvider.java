package com.tradepro.market;
import org.springframework.stereotype.Component; import java.math.BigDecimal; import java.time.Instant; import java.util.*;

@Component
public class DemoMarketDataProvider implements MarketDataProvider {
 private static final Map<String,String> PRICES=Map.of("RELIANCE","1280.00","INFY","1545.00","TCS","3420.00","HDFCBANK","1680.00","ITC","430.00","SBIN","820.00");
 public List<Quote> quotes(List<String> symbols){return symbols.stream().map(s->{String sym=s.trim().toUpperCase();String p=PRICES.get(sym);if(p==null)throw new IllegalArgumentException("Unknown demo symbol: "+sym);return new Quote(sym,new BigDecimal(p),new BigDecimal("0.00"),Instant.now(),"DEMO — NOT LIVE",true);}).toList();}
}
