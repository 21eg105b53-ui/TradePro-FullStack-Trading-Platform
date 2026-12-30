package com.tradepro.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="TP_HOLDINGS", uniqueConstraints=@UniqueConstraint(columnNames={"USER_ID","SYMBOL"}))
public class Holding {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="HOLDING_ID") private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="USER_ID") private User user;
 @Column(nullable=false,length=20) private String symbol;
 @Column(nullable=false,precision=19,scale=4) private BigDecimal quantity;
 @Column(name="AVERAGE_PRICE",nullable=false,precision=19,scale=4) private BigDecimal averagePrice;
 protected Holding(){}
 public Holding(User u,String s,BigDecimal q,BigDecimal p){user=u;symbol=s;quantity=q;averagePrice=p;}
 public Long getId(){return id;} public String getSymbol(){return symbol;} public BigDecimal getQuantity(){return quantity;}
 public BigDecimal getAveragePrice(){return averagePrice;}
 public void buy(BigDecimal q,BigDecimal p){BigDecimal total=quantity.multiply(averagePrice).add(q.multiply(p));quantity=quantity.add(q);averagePrice=total.divide(quantity,4,java.math.RoundingMode.HALF_UP);}
 public void sell(BigDecimal q){quantity=quantity.subtract(q);}
}