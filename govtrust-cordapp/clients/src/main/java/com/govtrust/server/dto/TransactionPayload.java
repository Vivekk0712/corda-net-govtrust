package com.govtrust.server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Webhook payload sent to the Python AI Orchestrator (Role-2's FastAPI).
 * Matches the Golden JSON Contract defined in the PRD.
 */
public class TransactionPayload {

    @JsonProperty("transaction_id")
    private String transactionId;
    @JsonProperty("sender_id")
    private String senderId;
    
    @JsonProperty("receiver_id")
    private String receiverId;
    private long amount;
    private String category;
    private String timestamp;

    public TransactionPayload() {}

    public TransactionPayload(String transactionId, String senderId, String receiverId,
                              long amount, String category, String timestamp) {
        this.transactionId = transactionId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.category = category;
        this.timestamp = timestamp;
    }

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
}
