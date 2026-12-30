package com.tradepro.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="TP_USERS")

public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="USER_ID") private Long id;
 @Column(name="FULL_NAME",nullable=false,length=100) private String name;
 @Column(name="EMAIL",nullable=false,unique=true,length=180) private String email;
 @Column(name="PASSWORD_HASH",nullable=false,length=100) private String passwordHash;
 @Column(name="CASH_BALANCE",nullable=false,precision=19,scale=4) private BigDecimal cashBalance=new BigDecimal("1000000");
 @Column(name="CREATED_AT",nullable=false) private Instant createdAt=Instant.now();
 
 protected User(){}
 
 public User(String n,String e,String p){name=n;email=e.toLowerCase();passwordHash=p;}
 public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
 public String getPasswordHash(){return passwordHash;} public BigDecimal getCashBalance(){return cashBalance;}
 public void setCashBalance(BigDecimal b){cashBalance=b;} public Instant getCreatedAt(){return createdAt;}

}
