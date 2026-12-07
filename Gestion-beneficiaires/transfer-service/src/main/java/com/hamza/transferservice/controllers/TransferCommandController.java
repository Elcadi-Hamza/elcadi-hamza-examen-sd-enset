package com.hamza.transferservice.controllers;

import com.hamza.transferservice.commands.CancelTransferCommand;
import com.hamza.transferservice.commands.CreateTransferCommand;
import com.hamza.transferservice.commands.ExecuteTransferCommand;
import com.hamza.transferservice.commands.RejectTransferCommand;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/commands/transfers")
@RequiredArgsConstructor
public class TransferCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public String create(@RequestBody CreateTransferCommand cmd) {
        return commandGateway.sendAndWait(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                cmd.beneficiaryId(), cmd.sourceRib(), cmd.amount(),
                cmd.description(), new Date(), cmd.type()));
    }

    @PutMapping("/{id}/execute")
    public void execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
    }

    @PutMapping("/{id}/reject")
    public void reject(@PathVariable String id) {
        commandGateway.sendAndWait(new RejectTransferCommand(id));
    }

    @PutMapping("/{id}/cancel")
    public void cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
    }
}