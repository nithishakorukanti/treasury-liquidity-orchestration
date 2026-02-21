package com.wise.treasury.entity;

public enum TransferStatus {
    QUEUED,
    ROUTED,
    SETTLED,
    FAILED,
    RETRY_PENDING
}
