package com.govqueue.service;

import com.govqueue.dto.AdminStatsResponse;
import com.govqueue.entity.Desk;
import com.govqueue.entity.TokenStatus;
import com.govqueue.repository.AppointmentRepository;
import com.govqueue.repository.DeskRepository;
import com.govqueue.repository.QueueTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service providing high-level analytics, KPIs and desk monitoring for Administrators.
 */
@Service
public class AdminService {

    private final AppointmentRepository appointmentRepository;
    private final QueueTokenRepository tokenRepository;
    private final DeskRepository deskRepository;

    public AdminService(AppointmentRepository appointmentRepository,
                        QueueTokenRepository tokenRepository,
                        DeskRepository deskRepository) {
        this.appointmentRepository = appointmentRepository;
        this.tokenRepository = tokenRepository;
        this.deskRepository = deskRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getDashboardStats() {
        AdminStatsResponse response = new AdminStatsResponse();

        long totalApts = appointmentRepository.count();
        long totalTokens = tokenRepository.count();
        long totalWaiting = tokenRepository.countByStatus(TokenStatus.WAITING);
        long totalServing = tokenRepository.countByStatus(TokenStatus.SERVING);
        long totalCompleted = tokenRepository.countByStatus(TokenStatus.COMPLETED);

        List<Desk> desks = deskRepository.findAll();

        List<AdminStatsResponse.DeskStatItem> deskStatItems = new ArrayList<>();
        for (Desk desk : desks) {
            long waitingCount = tokenRepository.countByDeskIdAndStatus(desk.getId(), TokenStatus.WAITING);
            long completedCount = tokenRepository.countByDeskIdAndStatus(desk.getId(), TokenStatus.COMPLETED);

            String officeName = desk.getOffice() != null ? desk.getOffice().getName() : "Government Office";
            String servingToken = desk.getCurrentServingToken() != null ? desk.getCurrentServingToken() : "IDLE";

            deskStatItems.add(new AdminStatsResponse.DeskStatItem(
                    desk.getId(),
                    desk.getName(),
                    officeName,
                    desk.getOfficerName(),
                    desk.getOfficerDesignation(),
                    desk.getQrCode(),
                    servingToken,
                    waitingCount,
                    completedCount
            ));
        }

        response.setTotalAppointments(totalApts);
        response.setTotalTokensToday(totalTokens);
        response.setTotalWaiting(totalWaiting);
        response.setTotalServing(totalServing);
        response.setTotalCompleted(totalCompleted);
        response.setActiveDesksCount(desks.size());
        response.setAverageWaitMinutes(12);
        response.setDeskStats(deskStatItems);

        return response;
    }
}
