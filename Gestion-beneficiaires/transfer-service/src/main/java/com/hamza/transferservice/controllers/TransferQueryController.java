package com.hamza.transferservice.controllers;

import com.hamza.transferservice.query.entities.Transfer;
import com.hamza.transferservice.query.queries.GetAllTransfersQuery;
import com.hamza.transferservice.query.queries.GetTransferByIdQuery;
import com.hamza.transferservice.query.queries.GetTransfersByBeneficiaryQuery;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/transfers")
@RequiredArgsConstructor
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Object>> all() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(Object.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Object>> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Object.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }
}