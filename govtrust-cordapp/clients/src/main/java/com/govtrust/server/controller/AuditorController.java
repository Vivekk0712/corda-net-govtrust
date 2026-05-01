package com.govtrust.server.controller;

import com.govtrust.server.config.NodeRPCConnection;
import com.govtrust.server.dto.TransactionResponse;
import com.govtrust.server.service.TreasuryService;
import net.corda.core.identity.Party;
import net.corda.core.node.NodeInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AuditorController: REST API for the React Auditor Portal.
 * Exposes read-only endpoints for the auditor dashboard.
 */
@RestController
@RequestMapping("/api/auditor")
@CrossOrigin(origins = "*")
public class AuditorController {

    private static final Logger logger = LoggerFactory.getLogger(AuditorController.class);

    private final TreasuryService treasuryService;
    private final NodeRPCConnection rpcConnection;

    public AuditorController(TreasuryService treasuryService, NodeRPCConnection rpcConnection) {
        this.treasuryService = treasuryService;
        this.rpcConnection = rpcConnection;
    }

    /**
     * GET /api/auditor/transactions
     * Lists all fund disbursements from the Auditor node's vault.
     * The Auditor has a complete view of all transactions.
     */
    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions() {
        List<TransactionResponse> transactions = treasuryService.getAuditorTransactions();
        return ResponseEntity.ok(transactions);
    }

    /**
     * GET /api/node-info
     * Returns the connected node's identity and network peers.
     * Useful for debugging and demo purposes.
     */
    @GetMapping("/node-info")
    public ResponseEntity<Map<String, Object>> getNodeInfo() {
        Map<String, Object> info = new HashMap<>();

        // Treasury node info
        NodeInfo treasuryInfo = rpcConnection.getTreasuryProxy().nodeInfo();
        info.put("treasury", treasuryInfo.getLegalIdentities().get(0).getName().toString());

        // Auditor node info
        NodeInfo auditorInfo = rpcConnection.getAuditorProxy().nodeInfo();
        info.put("auditor", auditorInfo.getLegalIdentities().get(0).getName().toString());

        // Network peers
        List<String> peers = rpcConnection.getTreasuryProxy().networkMapSnapshot().stream()
                .flatMap(nodeInfo -> nodeInfo.getLegalIdentities().stream())
                .map(party -> party.getName().toString())
                .collect(Collectors.toList());
        info.put("networkPeers", peers);

        return ResponseEntity.ok(info);
    }
}
