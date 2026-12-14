package com.govqueue.dto;

import java.util.List;

public class AdminStatsResponse {

    private long totalAppointments;
    private long totalTokensToday;
    private long totalWaiting;
    private long totalServing;
    private long totalCompleted;
    private int activeDesksCount;
    private int averageWaitMinutes;
    private List<DeskStatItem> deskStats;

    public AdminStatsResponse() {}

    public static class DeskStatItem {
        private String id;
        private String name;
        private String officeName;
        private String officerName;
        private String officerDesignation;
        private String qrCode;
        private String currentServingToken;
        private long waitingCount;
        private long completedCount;

        public DeskStatItem() {}

        public DeskStatItem(String id, String name, String officeName, String officerName,
                            String officerDesignation, String qrCode, String currentServingToken,
                            long waitingCount, long completedCount) {
            this.id = id;
            this.name = name;
            this.officeName = officeName;
            this.officerName = officerName;
            this.officerDesignation = officerDesignation;
            this.qrCode = qrCode;
            this.currentServingToken = currentServingToken;
            this.waitingCount = waitingCount;
            this.completedCount = completedCount;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getOfficeName() { return officeName; }
        public void setOfficeName(String officeName) { this.officeName = officeName; }

        public String getOfficerName() { return officerName; }
        public void setOfficerName(String officerName) { this.officerName = officerName; }

        public String getOfficerDesignation() { return officerDesignation; }
        public void setOfficerDesignation(String officerDesignation) { this.officerDesignation = officerDesignation; }

        public String getQrCode() { return qrCode; }
        public void setQrCode(String qrCode) { this.qrCode = qrCode; }

        public String getCurrentServingToken() { return currentServingToken; }
        public void setCurrentServingToken(String currentServingToken) { this.currentServingToken = currentServingToken; }

        public long getWaitingCount() { return waitingCount; }
        public void setWaitingCount(long waitingCount) { this.waitingCount = waitingCount; }

        public long getCompletedCount() { return completedCount; }
        public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }
    }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public long getTotalTokensToday() { return totalTokensToday; }
    public void setTotalTokensToday(long totalTokensToday) { this.totalTokensToday = totalTokensToday; }

    public long getTotalWaiting() { return totalWaiting; }
    public void setTotalWaiting(long totalWaiting) { this.totalWaiting = totalWaiting; }

    public long getTotalServing() { return totalServing; }
    public void setTotalServing(long totalServing) { this.totalServing = totalServing; }

    public long getTotalCompleted() { return totalCompleted; }
    public void setTotalCompleted(long totalCompleted) { this.totalCompleted = totalCompleted; }

    public int getActiveDesksCount() { return activeDesksCount; }
    public void setActiveDesksCount(int activeDesksCount) { this.activeDesksCount = activeDesksCount; }

    public int getAverageWaitMinutes() { return averageWaitMinutes; }
    public void setAverageWaitMinutes(int averageWaitMinutes) { this.averageWaitMinutes = averageWaitMinutes; }

    public List<DeskStatItem> getDeskStats() { return deskStats; }
    public void setDeskStats(List<DeskStatItem> deskStats) { this.deskStats = deskStats; }
}
