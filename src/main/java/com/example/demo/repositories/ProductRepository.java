package com.example.demo.repositories;

import com.example.demo.entities.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("""
        select p from Product p
        where (:q is null or lower(p.name) like concat('%', lower(cast(:q as string)), '%'))
        and (:minPrice is null or p.price >= :minPrice)
        and (:maxPrice is null or p.price <= :maxPrice)
        and (:discountOnly = false or coalesce(p.discountPercent, 0) > 0 or coalesce(p.discountFlat, 0) > 0)
        order by p.id desc
        """)
List<Product> search(String q, Double minPrice, Double maxPrice, boolean discountOnly);
}
