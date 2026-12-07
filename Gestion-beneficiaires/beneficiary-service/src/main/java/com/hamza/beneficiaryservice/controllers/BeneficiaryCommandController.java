package com.hamza.beneficiaryservice.controllers;

import com.hamza.beneficiaryservice.commands.CreateBeneficiaryCommand;
import com.hamza.beneficiaryservice.commands.UpdateBeneficiaryCommand;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/commands/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public String create(@RequestBody CreateBeneficiaryCommand cmd) {
        return commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @PutMapping("/{id}")
    public void update(@PathVariable String id, @RequestBody UpdateBeneficiaryCommand cmd) {
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(
                id, cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }
}