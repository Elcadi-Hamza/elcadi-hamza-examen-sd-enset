package com.hamza.transferservice.events;

import com.hamza.transferservice.enums.TransferStatus;
import com.hamza.transferservice.enums.TransferType;

import java.util.Date;

public record TransferCreatedEvent(
        String id,
        String beneficiaryId,
        String sourceRib,
        double amount,
        String description,
        Date date,
        TransferType type,
        TransferStatus status) {
}