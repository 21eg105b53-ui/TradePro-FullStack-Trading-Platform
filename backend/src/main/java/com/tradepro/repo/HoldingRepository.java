package com.tradepro.repo;
import com.tradepro.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface HoldingRepository extends JpaRepository<Holding,Long>{List<Holding> findByUser(User user); Optional<Holding> findByUserAndSymbol(User user,String symbol);}
