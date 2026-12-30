package com.tradepro.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="TP_ORDERS")

public class TradeOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="ORDER_ID") private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="USER_ID") private User user;
 @Column(nullable=false,length=20) private String symbol;
 @Column(nullable=false,length=4) private String side;
 @Column(name="ORDER_TYPE",nullable=false,length=10) private String orderType;
 @Column(nullable=false,precision=19,scale=4) private BigDecimal quantity;
 @Column(name="EXECUTION_PRICE",precision=19,scale=4) private BigDecimal executionPrice;
 @Column(nullable=false,length=20) private String status;
 @Column(name="TRADE_MODE",nullable=false,length=10)
 
 private String mode="PAPER";
 @Column(name="CREATED_AT",nullable=false) private Instant createdAt=Instant.now();
 protected TradeOrder(){}
 public TradeOrder(User u,String s,String side,String type,BigDecimal q,BigDecimal p,String status){user=u;symbol=s;this.side=side;orderType=type;quantity=q;executionPrice=p;this.status=status;}
 public Long getId(){return id;} public String getSymbol(){return symbol;} public String getSide(){return side;}
 public String getOrderType(){return orderType;} public BigDecimal getQuantity(){return quantity;}
 public BigDecimal getExecutionPrice(){return executionPrice;} public String getStatus(){return status;}
 public String getMode(){return mode;} public Instant getCreatedAt(){return createdAt;}
 public void setStatus(String s){status=s;}
}
