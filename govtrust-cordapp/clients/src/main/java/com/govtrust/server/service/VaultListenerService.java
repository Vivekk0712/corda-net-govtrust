package com.govtrust.server.service;

import com.govtrust.server.config.NodeRPCConnection;
import com.govtrust.server.dto.TransactionPayload;
import com.govtrust.states.FundState;
import net.corda.core.contracts.StateAndRef;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.messaging.DataFeed;
import net.corda.core.node.services.Vault;
import net.corda.core.node.services.vault.QueryCriteria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

/**
 * VaultListenerService: The critical bridge between Corda and the AI Orchestrator.
 *
 * Uses vaultTrackBy() on the Auditor node to reactively listen for new FundState
 * entries. When a new transaction is committed, it wraps the data in JSON and
 * POSTs it to the Python AI backend for real-time audit evaluation.
 */
@Service
public class VaultListenerService {

    private static final Logger logger = LoggerFactory.getLogger(VaultListenerService.class);

    private final NodeRPCConnection rpcConnection;
    private final RestTemplate restTemplate;

    @Value("${govtrust.ai.webhook-url}")
    private String aiWebhookUrl;

    public VaultListenerService(NodeRPCConnection rpcConnection) {
        this.rpcConnection = rpcConnection;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Start listening for vault updates on the Auditor node immediately after
     * Spring Boot connects to Corda.
     */
    @PostConstruct
    public void startVaultListener() {
        try {
            CordaRPCOps auditorProxy = rpcConnection.getAuditorProxy();

            logger.info("Starting vault listener on Auditor node...");

            // Track all new FundState entries in the Auditor's vault
            DataFeed<Vault.Page<FundState>, Vault.Update<FundState>> feed =
                    auditorProxy.vaultTrack(FundState.class);

            // Subscribe to updates (reactive observable)
            feed.getUpdates().subscribe(
                    update -> {
                        logger.info("Vault update detected! {} new states produced.", update.getProduced().size());

                        update.getProduced().forEach(stateAndRef -> {
                            FundState state = stateAndRef.getState().getData();

                            // Map Corda state to the Golden JSON Contract payload
                            TransactionPayload payload = new TransactionPayload(
                                    state.getLinearId().getId().toString(),
                                    state.getSender().getName().toString(),
                                    state.getRecipient().getName().toString(),
                                    state.getAmount(),
                                    state.getCategory(),
                                    state.getTimestamp()
                            );

                            // POST to Python AI Orchestrator
                            try {
                                logger.info("Sending transaction {} to AI Orchestrator at {}",
                                        payload.getTransactionId(), aiWebhookUrl);
                                restTemplate.postForObject(aiWebhookUrl, payload, String.class);
                                logger.info("AI Orchestrator notified successfully for tx: {}",
                                        payload.getTransactionId());
                            } catch (Exception e) {
                                // Don't crash if AI is offline — ledger continues to function
                                logger.warn("Failed to notify AI Orchestrator for tx {}: {}",
                                        payload.getTransactionId(), e.getMessage());
                            }
                        });
                    },
                    error -> logger.error("Vault listener error: {}", error.getMessage())
            );

            logger.info("Vault listener active. Monitoring for new fund disbursements...");

        } catch (Exception e) {
            logger.error("Failed to start vault listener: {}", e.getMessage());
            logger.warn("The AI webhook will not function until this is resolved.");
        }
    }
}
