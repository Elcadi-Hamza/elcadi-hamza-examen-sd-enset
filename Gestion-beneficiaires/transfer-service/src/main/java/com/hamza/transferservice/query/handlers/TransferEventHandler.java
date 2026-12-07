package com.hamza.transferservice.query.handlers;

import com.hamza.transferservice.enums.TransferStatus;
import com.hamza.transferservice.events.TransferCanceledEvent;
import com.hamza.transferservice.events.TransferCreatedEvent;
import com.hamza.transferservice.events.TransferExecutedEvent;
import com.hamza.transferservice.events.TransferRejectedEvent;
import com.hamza.transferservice.query.entities.Transfer;
import com.hamza.transferservice.query.repositories.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferEventHandler {

    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent e) {
        repository.save(Transfer.builder()
                .id(e.id())
                .beneficiaryId(e.beneficiaryId())
                .sourceRib(e.sourceRib())
                .amount(e.amount())
                .description(e.description())
                .transferDate(e.date())
                .type(e.type())
                .status(e.status())
                .build());
    }

    @EventHandler
    public void on(TransferExecutedEvent e) {
        updateStatus(e.id(), TransferStatus.EXECUTED);
    }

    @EventHandler
    public void on(TransferRejectedEvent e) {
        updateStatus(e.id(), TransferStatus.REJECTED);
    }

    @EventHandler
    public void on(TransferCanceledEvent e) {
        updateStatus(e.id(), TransferStatus.CANCELED);
    }

    private void updateStatus(String id, TransferStatus status) {
        repository.findById(id).ifPresent(t -> {
            t.setStatus(status);
            repository.save(t);
        });
    }
}