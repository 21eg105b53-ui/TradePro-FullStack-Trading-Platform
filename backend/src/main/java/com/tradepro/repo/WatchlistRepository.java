package com.tradepro.repo;
import com.tradepro.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface WatchlistRepository extends JpaRepository<WatchlistItem,Long>{List<WatchlistItem> findByUser(User user); Optional<WatchlistItem> findByUserAndSymbol(User user,String symbol);}
