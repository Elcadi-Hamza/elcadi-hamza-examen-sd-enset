package com.hamza.transferservice.commands;

import com.hamza.transferservice.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.Date;

public record CreateTransferCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaryId,
        String sourceRib,
        double amount,
        String description,
        Date date,
        TransferType type) {
}