package com.govqueue.repository;

import com.govqueue.entity.Desk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeskRepository extends JpaRepository<Desk, String> {

    Optional<Desk> findByQrCodeIgnoreCase(String qrCode);

    List<Desk> findByDepartmentId(String departmentId);

    List<Desk> findByOfficeId(String officeId);
}
