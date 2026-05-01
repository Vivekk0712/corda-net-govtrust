package com.govtrust.server.dto;

/**
 * Incoming request payload from the React Treasury Portal.
 * Example: { "vendor": "Acme Transport Tech", "amount": 50000, "category": "road_construction" }
 */
public class TransferRequest {

    private String vendor;
    private long amount;
    private String category;

    public TransferRequest() {}

    public TransferRequest(String vendor, long amount, String category) {
        this.vendor = vendor;
        this.amount = amount;
        this.category = category;
    }

    public String getVendor() { return vendor; }
    public void setVendor(String vendor) { this.vendor = vendor; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
