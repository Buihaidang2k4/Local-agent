package com.localagent.repository;

import com.localagent.model.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemoryRepository extends JpaRepository<Memory, String> {

    Page<Memory> findAllByOrderByCreatedAtDesc(Pageable pageable);

    boolean existsByContentIgnoreCase(String content);
}
