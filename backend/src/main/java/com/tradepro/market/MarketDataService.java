package com.tradepro.market;
import org.springframework.stereotype.Service; import java.util.*;
@Service public class MarketDataService {
 private final MarketDataProvider provider; public MarketDataService(MarketDataProvider p){provider=p;}
 public List<MarketDataProvider.Quote> quotes(String csv){List<String> symbols=Arrays.stream(csv.split(",")).map(String::trim).filter(s->!s.isBlank()).distinct().limit(20).toList();if(symbols.isEmpty())throw new IllegalArgumentException("Provide at least one symbol");return provider.quotes(symbols);}
 public List<Map<String,String>> search(String q){String query=q.toUpperCase();return List.of("RELIANCE","INFY","TCS","HDFCBANK","ITC","SBIN").stream().filter(s->s.contains(query)).map(s->Map.of("symbol",s,"name",s)).toList();}
}
