package com.tradepro.service;
import com.tradepro.domain.*; import com.tradepro.market.*; import com.tradepro.repo.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.*; import java.util.*;

@Service
public class TradeService {
 private final CurrentUser current; private final UserRepository users; private final OrderRepository orders; private final HoldingRepository holdings; private final MarketDataService market;
 public TradeService(CurrentUser c,UserRepository u,OrderRepository o,HoldingRepository h,MarketDataService m){current=c;users=u;orders=o;holdings=h;market=m;}
 @Transactional public TradeOrder paperOrder(String symbol,String side,BigDecimal qty,String type){
  if(!List.of("BUY","SELL").contains(side))throw new IllegalArgumentException("Side must be BUY or SELL");
  if(!"MARKET".equals(type))throw new IllegalArgumentException("Only MARKET orders are enabled in this starter");
  if(qty==null||qty.signum()<=0||qty.scale()>4)throw new IllegalArgumentException("Quantity must be positive (maximum 4 decimal places)");
  User u=current.get();var quote=market.quotes(symbol).get(0);BigDecimal price=quote.price();BigDecimal gross=price.multiply(qty).setScale(4,RoundingMode.HALF_UP);
  Holding holding=holdings.findByUserAndSymbol(u,symbol).orElse(null);
  if("BUY".equals(side)){
   if(u.getCashBalance().compareTo(gross)<0)throw new IllegalArgumentException("Insufficient virtual cash balance");
   u.setCashBalance(u.getCashBalance().subtract(gross));
   if(holding==null)holdings.save(new Holding(u,symbol,qty,price));else holding.buy(qty,price);
  }else{
   if(holding==null||holding.getQuantity().compareTo(qty)<0)throw new IllegalArgumentException("Insufficient holdings to sell");
   holding.sell(qty);u.setCashBalance(u.getCashBalance().add(gross));
   if(holding.getQuantity().compareTo(BigDecimal.ZERO)==0)holdings.delete(holding);
  }
  users.save(u);return orders.save(new TradeOrder(u,symbol,side,type,qty,price,"EXECUTED"));
 }
 @Transactional(readOnly=true) public List<TradeOrder> orders(){return orders.findByUserOrderByCreatedAtDesc(current.get());}
 @Transactional(readOnly=true) public List<Holding> holdings(){return holdings.findByUser(current.get());}
}
