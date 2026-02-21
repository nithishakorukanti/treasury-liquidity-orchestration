package com.wise.treasury.controller;

import com.wise.treasury.entity.TransferInstruction;
import com.wise.treasury.service.LiquidityRoutingService;
import com.wise.treasury.service.TreasuryOrchestrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/treasury")
@CrossOrigin(origins = "*")
public class TreasuryController {

    private final TreasuryOrchestrationService orchestrationService;
    private final LiquidityRoutingService routingService;

    public TreasuryController(TreasuryOrchestrationService orchestrationService,
                              LiquidityRoutingService routingService) {
        this.orchestrationService = orchestrationService;
        this.routingService = routingService;
    }

    @PostMapping("/transfers")
    public TransferInstruction createTransfer(@Valid @RequestBody TransferInstruction payload) {
        return orchestrationService.queueTransfer(payload);
    }

    @PatchMapping("/transfers/{reference}/settle")
    public TransferInstruction settle(@PathVariable String reference) {
        return orchestrationService.settle(reference);
    }

    @GetMapping("/transfers")
    public List<TransferInstruction> listTransfers() {
        return orchestrationService.listTransfers();
    }

    @GetMapping("/reconciliation/{reference}")
    public Map<String, Object> reconcile(@PathVariable String reference) {
        boolean balanced = orchestrationService.reconcile(reference);
        return Map.of("transferReference", reference, "balanced", balanced);
    }

    @GetMapping("/route")
    public Map<String, Object> route(@RequestParam String sourceCurrency,
                                     @RequestParam String destinationCurrency,
                                     @RequestParam BigDecimal amount) {
        String route = routingService.selectBestRoute(sourceCurrency, destinationCurrency, amount);
        BigDecimal fee = routingService.estimateFee(route);
        return Map.of("route", route, "estimatedFee", fee);
    }
}
