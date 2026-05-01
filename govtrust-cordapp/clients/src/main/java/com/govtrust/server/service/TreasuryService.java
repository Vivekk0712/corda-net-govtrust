package com.govtrust.server.service;

import com.govtrust.flows.IssueFundFlow;
import com.govtrust.server.config.NodeRPCConnection;
import com.govtrust.server.dto.TransactionResponse;
import com.govtrust.server.dto.TransferRequest;
import com.govtrust.states.FundState;
import net.corda.core.contracts.StateAndRef;
import net.corda.core.identity.CordaX500Name;
import net.corda.core.identity.Party;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.transactions.SignedTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * TreasuryService: Business logic layer for fund disbursement operations.
 * Wraps Corda RPC calls to initiate flows and query vaults.
 */
@Service
public class TreasuryService {

    private static final Logger logger = LoggerFactory.getLogger(TreasuryService.class);

    private final NodeRPCConnection rpcConnection;

    public TreasuryService(NodeRPCConnection rpcConnection) {
        this.rpcConnection = rpcConnection;
    }

    /**
     * Initiates a fund disbursement flow on the Treasury node.
     * Returns the transaction ID (linearId) of the new FundState.
     */
    public TransactionResponse initiateTransfer(TransferRequest request) throws Exception {
        CordaRPCOps proxy = rpcConnection.getTreasuryProxy();

        // Look up the Vendor node by name
        // The vendor name from the frontend maps to a Corda node identity
        Party vendor = resolveVendor(proxy);

        logger.info("Initiating fund transfer: {} INR to {} for category '{}'",
                request.getAmount(), vendor.getName(), request.getCategory());

        // Start the IssueFundFlow on the Treasury node
        SignedTransaction signedTx = proxy.startTrackedFlowDynamic(
                IssueFundFlow.Initiator.class,
                request.getAmount(),
                vendor,
                request.getCategory()
        ).getReturnValue().get();

        // Extract the FundState from the committed transaction
        FundState fundState = signedTx.getTx().outputsOfType(FundState.class).get(0);

        logger.info("Fund transfer committed. TX ID: {}", fundState.getLinearId().getId());

        return new TransactionResponse(
                fundState.getLinearId().getId().toString(),
                fundState.getSender().getName().toString(),
                fundState.getRecipient().getName().toString(),
                fundState.getAmount(),
                fundState.getCategory(),
                fundState.getTimestamp()
        );
    }

    /**
     * Queries the Treasury node's vault for all FundState entries.
     */
    public List<TransactionResponse> getAllTransactions() {
        CordaRPCOps proxy = rpcConnection.getTreasuryProxy();
        List<StateAndRef<FundState>> states = proxy.vaultQuery(FundState.class).getStates();

        return states.stream()
                .map(stateAndRef -> {
                    FundState state = stateAndRef.getState().getData();
                    return new TransactionResponse(
                            state.getLinearId().getId().toString(),
                            state.getSender().getName().toString(),
                            state.getRecipient().getName().toString(),
                            state.getAmount(),
                            state.getCategory(),
                            state.getTimestamp()
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Resolves the Vendor Party from the network map.
     * In the hackathon setup, there's a single Vendor node.
     */
    private Party resolveVendor(CordaRPCOps proxy) {
        // Find the Vendor node from known peers
        Set<Party> peers = proxy.networkMapSnapshot().stream()
                .flatMap(nodeInfo -> nodeInfo.getLegalIdentities().stream())
                .collect(Collectors.toSet());

        return peers.stream()
                .filter(party -> party.getName().getOrganisation().equals("Vendor"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Vendor node not found on the network."));
    }

    /**
     * Queries the Auditor node's vault for all FundState entries.
     */
    public List<TransactionResponse> getAuditorTransactions() {
        CordaRPCOps proxy = rpcConnection.getAuditorProxy();
        List<StateAndRef<FundState>> states = proxy.vaultQuery(FundState.class).getStates();

        return states.stream()
                .map(stateAndRef -> {
                    FundState state = stateAndRef.getState().getData();
                    return new TransactionResponse(
                            state.getLinearId().getId().toString(),
                            state.getSender().getName().toString(),
                            state.getRecipient().getName().toString(),
                            state.getAmount(),
                            state.getCategory(),
                            state.getTimestamp()
                    );
                })
                .collect(Collectors.toList());
    }
}
