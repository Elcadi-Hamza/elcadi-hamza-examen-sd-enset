package com.hamza.beneficiaryservice.aggregates;

import com.hamza.beneficiaryservice.commands.CreateBeneficiaryCommand;
import com.hamza.beneficiaryservice.commands.UpdateBeneficiaryCommand;
import com.hamza.beneficiaryservice.enums.PersonType;
import com.hamza.beneficiaryservice.events.BeneficiaryCreatedEvent;
import com.hamza.beneficiaryservice.events.BeneficiaryUpdatedEvent;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        validate(cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand cmd) {
        validate(cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent e) {
        this.id = e.id();
        this.nom = e.nom();
        this.prenom = e.prenom();
        this.rib = e.rib();
        this.type = e.type();
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent e) {
        this.nom = e.nom();
        this.prenom = e.prenom();
        this.rib = e.rib();
        this.type = e.type();
    }

    private void validate(String nom, String prenom, String rib, PersonType type) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom est obligatoire");
        if (prenom == null || prenom.isBlank())
            throw new IllegalArgumentException("Le prénom est obligatoire");
        if (type == null)
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        if (!simulateRibValidationService(rib))
            throw new IllegalArgumentException("RIB invalide : " + rib);
    }

    private boolean simulateRibValidationService(String rib) {
        return rib != null && rib.matches("\\d{24}");
    }
}