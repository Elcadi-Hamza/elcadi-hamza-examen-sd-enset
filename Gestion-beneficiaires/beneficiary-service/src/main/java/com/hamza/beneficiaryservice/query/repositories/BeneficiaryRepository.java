package com.hamza.beneficiaryservice.query.repositories;

import com.hamza.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}