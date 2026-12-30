package com.tradepro.api;
import com.tradepro.domain.*;import com.tradepro.market.*;import com.tradepro.repo.*;import com.tradepro.service.*;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;import java.util.*;
@RestController @RequestMapping("/api")
public class ApiController {
 private final CurrentUser current;private final TradeService trades;private final MarketDataService market;private final WatchlistRepository watch;
 public ApiController(CurrentUser c,TradeService t,MarketDataService m,WatchlistRepository w){current=c;trades=t;market=m;watch=w;}
 public record OrderRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9._-]{1,20}") String symbol,@NotBlank String side,@NotNull @DecimalMin("0.0001") BigDecimal quantity,@NotBlank String orderType){}
 public record SymbolRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9._-]{1,20}") String symbol){}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP","app","TradePro");}
 @GetMapping("/me") public Map<String,Object> me(){User u=current.get();return Map.of("name",u.getName(),"email",u.getEmail(),"cashBalance",u.getCashBalance(),"mode","PAPER");}
 @GetMapping("/market/quotes") public List<MarketDataProvider.Quote> quotes(@RequestParam String symbols){return market.quotes(symbols);}
 @GetMapping("/market/search") public List<Map<String,String>> search(@RequestParam(defaultValue="") String q){return market.search(q);}
 @GetMapping("/orders") public List<Map<String,Object>> orders(){return trades.orders().stream().map(o->Map.<String,Object>of("id",o.getId(),"symbol",o.getSymbol(),"side",o.getSide(),"quantity",o.getQuantity(),"orderType",o.getOrderType(),"price",o.getExecutionPrice(),"status",o.getStatus(),"mode",o.getMode(),"createdAt",o.getCreatedAt())).toList();}
 @PostMapping("/orders") public ResponseEntity<?> order(@Valid @RequestBody OrderRequest r){TradeOrder o=trades.paperOrder(r.symbol().toUpperCase(),r.side().toUpperCase(),r.quantity(),r.orderType().toUpperCase());return ResponseEntity.status(201).body(Map.of("id",o.getId(),"symbol",o.getSymbol(),"status",o.getStatus(),"executionPrice",o.getExecutionPrice(),"mode","PAPER"));}
 @GetMapping("/portfolio") public Map<String,Object> portfolio(){User u=current.get();List<Map<String,Object>> rows=trades.holdings().stream().map(h->{var q=market.quotes(h.getSymbol()).get(0);BigDecimal value=h.getQuantity().multiply(q.price());BigDecimal cost=h.getQuantity().multiply(h.getAveragePrice());return Map.<String,Object>of("symbol",h.getSymbol(),"quantity",h.getQuantity(),"averagePrice",h.getAveragePrice(),"lastPrice",q.price(),"marketValue",value,"unrealizedPnl",value.subtract(cost));}).toList();BigDecimal invested=rows.stream().map(x->(BigDecimal)x.get("marketValue")).reduce(BigDecimal.ZERO,BigDecimal::add);return Map.of("cashBalance",u.getCashBalance(),"holdings",rows,"marketValue",invested,"totalAccountValue",u.getCashBalance().add(invested));}
 @GetMapping("/watchlist") public List<String> watchlist(){return watch.findByUser(current.get()).stream().map(WatchlistItem::getSymbol).toList();}
 @PostMapping("/watchlist") public ResponseEntity<?> addWatch(@Valid @RequestBody SymbolRequest r){String s=r.symbol().toUpperCase();if(watch.findByUserAndSymbol(current.get(),s).isEmpty())watch.save(new WatchlistItem(current.get(),s));return ResponseEntity.status(201).body(Map.of("symbol",s));}
 @DeleteMapping("/watchlist/{symbol}") public ResponseEntity<?> deleteWatch(@PathVariable String symbol){watch.findByUserAndSymbol(current.get(),symbol.toUpperCase()).ifPresent(watch::delete);return ResponseEntity.noContent().build();}
 }