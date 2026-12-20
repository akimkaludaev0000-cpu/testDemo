package com.example.demo.model;

/**
 * Lifecycle of a test drive request:
 * PENDING -> APPROVED -> COMPLETED
 * PENDING -> REJECTED
 * PENDING / APPROVED -> CANCELLED (by the customer)
 */
public enum TestDriveStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED,
    CANCELLED;

    public boolean canChangeTo(TestDriveStatus next) {
        return switch (this) {
            case PENDING -> next == APPROVED || next == REJECTED || next == CANCELLED;
            case APPROVED -> next == COMPLETED || next == CANCELLED;
            default -> false;
        };
    }
}
