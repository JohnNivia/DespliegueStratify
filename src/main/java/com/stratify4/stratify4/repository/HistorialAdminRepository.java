package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.HistorialAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialAdminRepository extends JpaRepository<HistorialAdmin, Integer> {
}