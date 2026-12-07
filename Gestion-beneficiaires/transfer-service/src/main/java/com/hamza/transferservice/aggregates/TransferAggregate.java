package com.hamza.transferservice.aggregates;

import com.hamza.transferservice.commands.CancelTransferCommand;
import com.hamza.transferservice.commands.CreateTransferCommand;
import com.hamza.transferservice.commands.ExecuteTransferCommand;
import com.hamza.transferservice.commands.RejectTransferCommand;
import com.hamza.transferservice.enums.TransferStatus;
import com.hamza.transferservice.enums.TransferType;
import com.hamza.transferservice.events.TransferCanceledEvent;
import com.hamza.transferservice.events.TransferCreatedEvent;
import com.hamza.transferservice.events.TransferExecutedEvent;
import com.hamza.transferservice.events.TransferRejectedEvent;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.Date;

@Aggregate
@NoArgsConstructor
public class TransferAggregate {

    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private Date date;
    private TransferType type;
    private TransferStatus status;


    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank())
            throw new IllegalArgumentException("Le bénéficiaire est obligatoire");
        if (cmd.sourceRib() == null || cmd.sourceRib().isBlank())
            throw new IllegalArgumentException("Le RIB du compte débité est obligatoire");
        if (cmd.type() == null)
            throw new IllegalArgumentException("Le type de virement est obligatoire (NORMAL ou INSTANTANE)");
        if (cmd.amount() <= 100)
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        if (!simulateBalanceCheck(cmd.sourceRib(), cmd.amount()))
            throw new IllegalArgumentException("Solde insuffisant sur le compte " + cmd.sourceRib());

        AggregateLifecycle.apply(new TransferCreatedEvent(
                cmd.id(), cmd.beneficiaryId(), cmd.sourceRib(), cmd.amount(),
                cmd.description(), cmd.date(), cmd.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand cmd) {
        checkTransition(TransferStatus.EXECUTED);
        AggregateLifecycle.apply(new TransferExecutedEvent(cmd.id()));
    }

    @CommandHandler
    public void handle(RejectTransferCommand cmd) {
        checkTransition(TransferStatus.REJECTED);
        AggregateLifecycle.apply(new TransferRejectedEvent(cmd.id()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand cmd) {
        checkTransition(TransferStatus.CANCELED);
        AggregateLifecycle.apply(new TransferCanceledEvent(cmd.id()));
    }


    @EventSourcingHandler
    public void on(TransferCreatedEvent e) {
        this.id = e.id();
        this.beneficiaryId = e.beneficiaryId();
        this.sourceRib = e.sourceRib();
        this.amount = e.amount();
        this.description = e.description();
        this.date = e.date();
        this.type = e.type();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent e) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent e) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent e) {
        this.status = TransferStatus.CANCELED;
    }


    private void checkTransition(TransferStatus target) {
        if (status != TransferStatus.PENDING)
            throw new IllegalStateException(
                    "Transition interdite : " + status + " -> " + target);
    }

    private boolean simulateBalanceCheck(String rib, double amount) {
        double simulatedBalance = 10000;
        return simulatedBalance >= amount;
    }
}