package com.govqueue.dto;

import com.govqueue.entity.Desk;
import com.govqueue.entity.QueueToken;

import java.util.List;

public class DeskQueueResponse {

    private Desk desk;
    private QueueToken serving;
    private List<QueueToken> waiting;
    private List<QueueToken> completed;
    private int totalWaiting;
    private int totalCompleted;

    public DeskQueueResponse() {}

    public DeskQueueResponse(Desk desk, QueueToken serving, List<QueueToken> waiting,
                             List<QueueToken> completed, int totalWaiting, int totalCompleted) {
        this.desk = desk;
        this.serving = serving;
        this.waiting = waiting;
        this.completed = completed;
        this.totalWaiting = totalWaiting;
        this.totalCompleted = totalCompleted;
    }

    public Desk getDesk() {
        return desk;
    }

    public void setDesk(Desk desk) {
        this.desk = desk;
    }

    public QueueToken getServing() {
        return serving;
    }

    public void setServing(QueueToken serving) {
        this.serving = serving;
    }

    public List<QueueToken> getWaiting() {
        return waiting;
    }

    public void setWaiting(List<QueueToken> waiting) {
        this.waiting = waiting;
    }

    public List<QueueToken> getCompleted() {
        return completed;
    }

    public void setCompleted(List<QueueToken> completed) {
        this.completed = completed;
    }

    public int getTotalWaiting() {
        return totalWaiting;
    }

    public void setTotalWaiting(int totalWaiting) {
        this.totalWaiting = totalWaiting;
    }

    public int getTotalCompleted() {
        return totalCompleted;
    }

    public void setTotalCompleted(int totalCompleted) {
        this.totalCompleted = totalCompleted;
    }
}
