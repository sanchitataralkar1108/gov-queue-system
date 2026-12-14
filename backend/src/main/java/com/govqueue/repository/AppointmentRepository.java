package com.govqueue.repository;

import com.govqueue.entity.Appointment;
import com.govqueue.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByBookingId(String bookingId);

    List<Appointment> findByOfficeId(String officeId);

    List<Appointment> findByDeskId(String deskId);

    List<Appointment> findByPhone(String phone);

    List<Appointment> findByDeskIdAndAppointmentDate(String deskId, String appointmentDate);

    long countByStatus(AppointmentStatus status);
}
