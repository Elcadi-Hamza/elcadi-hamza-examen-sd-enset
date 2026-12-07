package com.hamza.beneficiaryservice.events;

import com.hamza.beneficiaryservice.enums.PersonType;

public record BeneficiaryCreatedEvent(
        String id, String nom, String prenom, String rib, PersonType type) {
}