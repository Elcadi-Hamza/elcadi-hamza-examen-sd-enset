package com.hamza.transferservice.query.handlers;

import com.hamza.transferservice.query.entities.Transfer;
import com.hamza.transferservice.query.queries.GetAllTransfersQuery;
import com.hamza.transferservice.query.queries.GetTransferByIdQuery;
import com.hamza.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import com.hamza.transferservice.query.repositories.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TransferQueryHandler {

    private final TransferRepository repository;

    @QueryHandler
    public List<Transfer> handle(GetAllTransfersQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return repository.findById(query.id())
                .orElse(null);
    }

    @QueryHandler
    public List<Transfer> handle(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.beneficiaryId());
    }
}