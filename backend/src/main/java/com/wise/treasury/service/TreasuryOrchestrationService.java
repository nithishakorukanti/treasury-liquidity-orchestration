package com.wise.treasury.service;

import com.wise.treasury.entity.LedgerEntry;
import com.wise.treasury.entity.TransferInstruction;
import com.wise.treasury.entity.TransferStatus;
import com.wise.treasury.repository.LedgerEntryRepository;
import com.wise.treasury.repository.TransferInstructionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class TreasuryOrchestrationService {

    private final TransferInstructionRepository transferRepo;
    private final LedgerEntryRepository ledgerRepo;
    private final LiquidityRoutingService routingService;

    public TreasuryOrchestrationService(
            TransferInstructionRepository transferRepo,
            LedgerEntryRepository ledgerRepo,
            LiquidityRoutingService routingService
    ) {
        this.transferRepo = transferRepo;
        this.ledgerRepo = ledgerRepo;
        this.routingService = routingService;
    }

    @Transactional
    public TransferInstruction queueTransfer(TransferInstruction request) {
        String route = routingService.selectBestRoute(
                request.getSourceCurrency(), request.getDestinationCurrency(), request.getAmount());

        request.setSelectedRoute(route);
        request.setStatus(TransferStatus.ROUTED);
        request.setCreatedAt(OffsetDateTime.now());

        TransferInstruction saved = transferRepo.save(request);

        postDoubleEntry(saved.getTransferReference(), saved.getAmount(), saved.getSourceCurrency());
        return saved;
    }

    @Transactional
    public TransferInstruction settle(String transferReference) {
        TransferInstruction transfer = transferRepo.findByTransferReference(transferReference)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found: " + transferReference));
        transfer.setStatus(TransferStatus.SETTLED);
        return transferRepo.save(transfer);
    }

    public List<TransferInstruction> listTransfers() {
        return transferRepo.findAll();
    }

    public boolean reconcile(String transferReference) {
        List<LedgerEntry> entries = ledgerRepo.findByTransferReference(transferReference);
        BigDecimal debit = entries.stream()
                .filter(e -> "DEBIT".equals(e.getEntryType()))
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = entries.stream()
                .filter(e -> "CREDIT".equals(e.getEntryType()))
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return debit.compareTo(credit) == 0 && !entries.isEmpty();
    }

    private void postDoubleEntry(String transferReference, BigDecimal amount, String currency) {
        LedgerEntry debit = new LedgerEntry();
        debit.setTransferReference(transferReference);
        debit.setEntryType("DEBIT");
        debit.setAmount(amount);
        debit.setCurrency(currency);
        debit.setPostedAt(OffsetDateTime.now());

        LedgerEntry credit = new LedgerEntry();
        credit.setTransferReference(transferReference);
        credit.setEntryType("CREDIT");
        credit.setAmount(amount);
        credit.setCurrency(currency);
        credit.setPostedAt(OffsetDateTime.now());

        ledgerRepo.save(debit);
        ledgerRepo.save(credit);
    }
}
