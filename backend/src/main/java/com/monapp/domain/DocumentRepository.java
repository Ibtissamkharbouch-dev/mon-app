package com.monapp.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {
    List<DocumentEntity> findAllByOrderByCreatedAtDesc();

    Page<DocumentEntity> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}