package com.govqueue.dto;

import com.govqueue.entity.Desk;
import com.govqueue.entity.QueueToken;
import com.govqueue.entity.TokenStatus;

public class TokenStatusResponse {

    private QueueToken token;
    private Desk desk;
    private QueueToken currentServing;
    private long peopleAhead;
    private long estimatedWaitMinutes;
    private TokenStatus status;

    public TokenStatusResponse() {}

    public TokenStatusResponse(QueueToken token, Desk desk, QueueToken currentServing,
                               long peopleAhead, long estimatedWaitMinutes, TokenStatus status) {
        this.token = token;
        this.desk = desk;
        this.currentServing = currentServing;
        this.peopleAhead = peopleAhead;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
        this.status = status;
    }

    public QueueToken getToken() {
        return token;
    }

    public void setToken(QueueToken token) {
        this.token = token;
    }

    public Desk getDesk() {
        return desk;
    }

    public void setDesk(Desk desk) {
        this.desk = desk;
    }

    public QueueToken getCurrentServing() {
        return currentServing;
    }

    public void setCurrentServing(QueueToken currentServing) {
        this.currentServing = currentServing;
    }

    public long getPeopleAhead() {
        return peopleAhead;
    }

    public void setPeopleAhead(long peopleAhead) {
        this.peopleAhead = peopleAhead;
    }

    public long getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    public void setEstimatedWaitMinutes(long estimatedWaitMinutes) {
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }
}
