package com.example.bouquet.repository;

import com.example.bouquet.entity.Flower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface FlowerRepository extends JpaRepository<Flower, Long> {

    List<Flower> findByActiveTrueOrderByCategoryAscIdAsc();

    Page<Flower> findByActiveTrue(Pageable pageable);

    /** 前台：关键词 + 分类 + 价格区间的条件查询 */
    @Query("""
            select f from Flower f
            where f.active = true
              and (:keyword is null or lower(f.name) like lower(concat('%', :keyword, '%'))
                   or lower(f.meaning) like lower(concat('%', :keyword, '%')))
              and (:category is null or f.category = :category)
              and (:minPrice is null or f.price >= :minPrice)
              and (:maxPrice is null or f.price <= :maxPrice)
            """)
    Page<Flower> search(@Param("keyword") String keyword,
                        @Param("category") String category,
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice,
                        Pageable pageable);

    /** 后台：包含下架花材的全量条件查询 */
    @Query("""
            select f from Flower f
            where (:keyword is null or lower(f.name) like lower(concat('%', :keyword, '%')))
              and (:category is null or f.category = :category)
            """)
    Page<Flower> searchAll(@Param("keyword") String keyword,
                           @Param("category") String category,
                           Pageable pageable);

    @Query("select distinct f.category from Flower f order by f.category")
    List<String> findCategories();

    long countByActiveTrue();
}
