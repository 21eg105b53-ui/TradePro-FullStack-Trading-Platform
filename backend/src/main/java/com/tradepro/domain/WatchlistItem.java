package com.tradepro.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="TP_WATCHLIST",uniqueConstraints=@UniqueConstraint(columnNames={"USER_ID","SYMBOL"}))

public class WatchlistItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="ITEM_ID") private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="USER_ID") private User user;
 @Column(nullable=false,length=20) private String symbol;
 @Column(name="ADDED_AT",nullable=false) private Instant addedAt=Instant.now();
 protected WatchlistItem(){} public WatchlistItem(User u,String s){user=u;symbol=s;}
 public String getSymbol(){return symbol;}
 }
