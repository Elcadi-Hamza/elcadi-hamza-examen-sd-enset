package com.hamza.beneficiaryservice.query.handlers;

import com.hamza.beneficiaryservice.query.entities.Beneficiary;
import com.hamza.beneficiaryservice.query.queries.GetAllBeneficiariesQuery;
import com.hamza.beneficiaryservice.query.queries.GetBeneficiaryByIdQuery;
import com.hamza.beneficiaryservice.query.repositories.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    @QueryHandler
    public List<Beneficiary> handle(GetAllBeneficiariesQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Optional<Beneficiary> handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id());
    }
}