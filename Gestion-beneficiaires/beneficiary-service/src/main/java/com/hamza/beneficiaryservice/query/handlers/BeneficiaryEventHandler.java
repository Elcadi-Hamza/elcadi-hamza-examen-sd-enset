package com.hamza.beneficiaryservice.query.handlers;

import com.hamza.beneficiaryservice.events.BeneficiaryCreatedEvent;
import com.hamza.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import com.hamza.beneficiaryservice.query.entities.Beneficiary;
import com.hamza.beneficiaryservice.query.repositories.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        repository.save(Beneficiary.builder()
                .id(e.id()).nom(e.nom()).prenom(e.prenom())
                .rib(e.rib()).type(e.type())
                .build());
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e) {
        repository.findById(e.id()).ifPresent(b -> {
            b.setNom(e.nom());
            b.setPrenom(e.prenom());
            b.setRib(e.rib());
            b.setType(e.type());
            repository.save(b);
        });
    }
}