package com.govqueue.repository;

import com.govqueue.entity.GovernmentOffice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OfficeRepository extends JpaRepository<GovernmentOffice, String> {
    Optional<GovernmentOffice> findByCode(String code);
}
