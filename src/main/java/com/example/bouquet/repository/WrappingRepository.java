package com.example.bouquet.repository;

import com.example.bouquet.entity.Wrapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WrappingRepository extends JpaRepository<Wrapping, Long> {

    List<Wrapping> findByActiveTrueOrderByPriceAsc();

    List<Wrapping> findAllByOrderByIdAsc();

    long countByActiveTrue();
}
