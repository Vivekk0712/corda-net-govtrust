package com.govtrust.server.config;

import net.corda.client.rpc.CordaRPCClient;
import net.corda.client.rpc.CordaRPCConnection;
import net.corda.core.messaging.CordaRPCOps;
import net.corda.core.utilities.NetworkHostAndPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * Manages persistent RPC connections to both the Treasury and Auditor Corda nodes.
 * Same pattern as the previous certificate verification project's NodeRPCConnection.
 */
@Component
public class NodeRPCConnection implements AutoCloseable {

    private static final Logger logger = LoggerFactory.getLogger(NodeRPCConnection.class);

    // --- Treasury Node Config ---
    @Value("${config.rpc.treasury.host}")
    private String treasuryHost;

    @Value("${config.rpc.treasury.port}")
    private int treasuryPort;

    @Value("${config.rpc.treasury.username}")
    private String treasuryUsername;

    @Value("${config.rpc.treasury.password}")
    private String treasuryPassword;

    // --- Auditor Node Config ---
    @Value("${config.rpc.auditor.host}")
    private String auditorHost;

    @Value("${config.rpc.auditor.port}")
    private int auditorPort;

    @Value("${config.rpc.auditor.username}")
    private String auditorUsername;

    @Value("${config.rpc.auditor.password}")
    private String auditorPassword;

    private CordaRPCConnection treasuryConnection;
    private CordaRPCConnection auditorConnection;
    private CordaRPCOps treasuryProxy;
    private CordaRPCOps auditorProxy;

    @PostConstruct
    public void initialiseNodeRPCConnections() {
        // Connect to Treasury Node
        logger.info("Connecting to Treasury Node at {}:{}...", treasuryHost, treasuryPort);
        NetworkHostAndPort treasuryAddress = new NetworkHostAndPort(treasuryHost, treasuryPort);
        CordaRPCClient treasuryClient = new CordaRPCClient(treasuryAddress);
        treasuryConnection = treasuryClient.start(treasuryUsername, treasuryPassword);
        treasuryProxy = treasuryConnection.getProxy();
        logger.info("Connected to Treasury Node: {}", treasuryProxy.nodeInfo().getLegalIdentities().get(0).getName());

        // Connect to Auditor Node
        logger.info("Connecting to Auditor Node at {}:{}...", auditorHost, auditorPort);
        NetworkHostAndPort auditorAddress = new NetworkHostAndPort(auditorHost, auditorPort);
        CordaRPCClient auditorClient = new CordaRPCClient(auditorAddress);
        auditorConnection = auditorClient.start(auditorUsername, auditorPassword);
        auditorProxy = auditorConnection.getProxy();
        logger.info("Connected to Auditor Node: {}", auditorProxy.nodeInfo().getLegalIdentities().get(0).getName());
    }

    public CordaRPCOps getTreasuryProxy() {
        return treasuryProxy;
    }

    public CordaRPCOps getAuditorProxy() {
        return auditorProxy;
    }

    @PreDestroy
    @Override
    public void close() {
        if (treasuryConnection != null) {
            treasuryConnection.notifyServerAndClose();
        }
        if (auditorConnection != null) {
            auditorConnection.notifyServerAndClose();
        }
    }
}
