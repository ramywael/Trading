package com.trading.portfolioservice.repository;

import com.trading.portfolioservice.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository extends JpaRepository<Holding,String> {
    public  Optional<Holding> findByUserIdAndSymbol(String userId, String symbol);




    // TL-11B: check and act in ONE statement. Returns rows changed: 1 = done, 0 = not enough shares.
    // Postgres locks the row, so a second SELL waits and then re-checks quantity >= :quantity.
    @Modifying
    @Query("""
        UPDATE Holding h
        SET h.quantity = h.quantity - :quantity,
            h.totalInvested = h.averageBuyPrice * (h.quantity - :quantity),
            h.updatedAt = LOCAL DATETIME
        WHERE h.userId = :userId AND h.symbol = :symbol AND h.quantity >= :quantity
        """)
    int removeShares(@Param("userId") String userId,
                     @Param("symbol") String symbol,
                     @Param("quantity") int quantity);

    List<Holding> findByUserIdAndQuantityGreaterThan(String userId, int quantity);


    @Modifying
    @Query("""
        UPDATE Holding h
        SET h.quantity = h.quantity + :quantity,
            h.totalInvested = h.averageBuyPrice * (h.quantity + :quantity),
            h.updatedAt = LOCAL DATETIME
        WHERE h.userId = :userId AND h.symbol = :symbol
        """)
    int restoreShares(@Param("userId") String userId,
                     @Param("symbol") String symbol,
                     @Param("quantity") int quantity);

}
