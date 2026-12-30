package com.tradepro.repo;
import com.tradepro.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface OrderRepository extends JpaRepository<TradeOrder,Long>{List<TradeOrder> findByUserOrderByCreatedAtDesc(User user); Optional<TradeOrder> findByIdAndUser(Long id,User user);}
