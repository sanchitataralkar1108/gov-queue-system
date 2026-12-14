package com.govqueue.entity;

/**
 * Lifecycle states of a Queue Token at a Desk counter.
 */
public enum TokenStatus {
    WAITING,
    SERVING,
    COMPLETED,
    CANCELLED,
    NO_SHOW
}
