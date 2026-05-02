package com.govtrust.server.dto;

import java.util.List;
import java.util.Arrays;

/**
 * Response DTO matching the Golden JSON Contract from the PRD.
 * Returned by all API endpoints for frontend and AI consumption.
 */
public class TransactionResponse {

    private String transactionId;
    private String senderId;
    private String receiverId;
    private long amount;
    private String category;
    private String timestamp;
    private String auditStatus;
    private AuditDetails auditDetails;
    private List<String> lineage;
    private String ledgerState;

    public TransactionResponse() {}

    public TransactionResponse(String transactionId, String senderId, String receiverId,
                               long amount, String category, String timestamp) {
        this.transactionId = transactionId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.category = category;
        this.timestamp = timestamp;
        this.auditStatus = "pending";
        this.auditDetails = null;
        this.lineage = Arrays.asList(senderId, receiverId);
        this.ledgerState = "PENDING";
    }

    // Getters and Setters
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }

    public AuditDetails getAuditDetails() { return auditDetails; }
    public void setAuditDetails(AuditDetails auditDetails) { this.auditDetails = auditDetails; }

    public List<String> getLineage() { return lineage; }
    public void setLineage(List<String> lineage) { this.lineage = lineage; }

    public String getLedgerState() { return ledgerState; }
    public void setLedgerState(String ledgerState) { this.ledgerState = ledgerState; }

    /**
     * Nested audit details object.
     */
    public static class AuditDetails {
        private String reason;
        private String citation;

        public AuditDetails() {}

        public AuditDetails(String reason, String citation) {
            this.reason = reason;
            this.citation = citation;
        }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public String getCitation() { return citation; }
        public void setCitation(String citation) { this.citation = citation; }
    }
}
