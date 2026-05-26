package com.example.demo.repositories;

import com.example.demo.entities.Order;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("""
        select distinct o from Order o
        left join o.items i
        left join i.product p
        left join o.user u
        where (:userId is null or u.id = :userId)
        and (:productName is null or lower(p.name) like concat('%', lower(cast(:productName as string)), '%'))
        and (:minTotal is null or o.totalSum >= :minTotal)
        and (:maxTotal is null or o.totalSum <= :maxTotal)
        order by o.id desc
        """)
List<Order> search(Long userId, String productName, Double minTotal, Double maxTotal);
}
