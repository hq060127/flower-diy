package com.example.bouquet.repository;

import com.example.bouquet.entity.Bouquet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BouquetRepository extends JpaRepository<Bouquet, Long> {

    List<Bouquet> findByOwnerIdOrderByUpdatedAtDesc(Long ownerId);

    Optional<Bouquet> findByIdAndOwnerId(Long id, Long ownerId);

    Page<Bouquet> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Bouquet> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<Bouquet> findTop6ByOrderByIdDesc();

    long countByStatus(String status);

    boolean existsByWrappingId(Long wrappingId);

    @Query("select count(b) from Bouquet b where b.owner.id = :ownerId")
    long countByOwner(@Param("ownerId") Long ownerId);
}
