package com.hamza.beneficiaryservice.events;

import com.hamza.beneficiaryservice.enums.PersonType;

public record BeneficiaryUpdatedEvent(
        String id, String nom, String prenom, String rib, PersonType type) {
}