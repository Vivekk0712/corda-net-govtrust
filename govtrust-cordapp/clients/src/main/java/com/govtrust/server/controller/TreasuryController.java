package com.govtrust.server.controller;

import com.govtrust.server.dto.TransactionResponse;
import com.govtrust.server.dto.TransferRequest;
import com.govtrust.server.service.TreasuryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * TreasuryController: REST API for the React Treasury Portal.
 * Exposes endpoints to initiate fund disbursements and list transactions.
 */
@RestController
@RequestMapping("/api/treasury")
@CrossOrigin(origins = "*")
public class TreasuryController {

    private static final Logger logger = LoggerFactory.getLogger(TreasuryController.class);

    private final TreasuryService treasuryService;

    public TreasuryController(TreasuryService treasuryService) {
        this.treasuryService = treasuryService;
    }

    /**
     * POST /api/treasury/transfer
     * Initiates a fund disbursement via Corda DLT.
     *
     * Input:  { "vendor": "Acme Transport", "amount": 50000, "category": "road_construction" }
     * Output: { "transactionId": "...", "senderId": "...", "amount": 50000, ... }
     */
    @PostMapping("/transfer")
    public ResponseEntity<?> initiateTransfer(@RequestBody TransferRequest request) {
        try {
            logger.info("Received transfer request: {} INR for category '{}'",
                    request.getAmount(), request.getCategory());

            TransactionResponse response = treasuryService.initiateTransfer(request);

            logger.info("Transfer committed successfully. TX ID: {}", response.getTransactionId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Transfer failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Transfer failed",
                            "message", e.getMessage()
                    ));
        }
    }

    /**
     * GET /api/treasury/transactions
     * Lists all fund disbursements from the Treasury node's vault.
     */
    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions() {
        List<TransactionResponse> transactions = treasuryService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }
}
