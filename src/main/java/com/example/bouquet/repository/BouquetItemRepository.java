package com.example.bouquet.repository;

import com.example.bouquet.entity.BouquetItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BouquetItemRepository extends JpaRepository<BouquetItem, Long> {

    /** 数据统计：各花材累计使用支数排行 */
    @Query("""
            select bi.flower.name, sum(bi.quantity)
            from BouquetItem bi
            group by bi.flower.id, bi.flower.name
            order by sum(bi.quantity) desc
            """)
    List<Object[]> topFlowers();

    boolean existsByFlowerId(Long flowerId);

    @Modifying
    @Query("delete from BouquetItem bi where bi.bouquet.id = :bouquetId")
    void deleteByBouquetId(@Param("bouquetId") Long bouquetId);
}
