package com.govtrust.states;

import com.govtrust.contracts.FundContract;
import net.corda.core.contracts.BelongsToContract;
import net.corda.core.contracts.LinearState;
import net.corda.core.contracts.UniqueIdentifier;
import net.corda.core.identity.AbstractParty;
import net.corda.core.identity.Party;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

/**
 * FundState represents a government fund disbursement on the Corda ledger.
 * Used for tracking Panchayat Development Funds, infrastructure payments,
 * and any government procurement transactions.
 *
 * Participants: sender (Treasury), recipient (Vendor), auditor (Observer)
 * — All three receive a copy of every transaction.
 */
@BelongsToContract(FundContract.class)
public class FundState implements LinearState {

    private final long amount;
    private final Party sender;
    private final Party recipient;
    private final Party auditor;
    private final String category;
    private final String timestamp;
    private final UniqueIdentifier linearId;

    public FundState(long amount, Party sender, Party recipient, Party auditor,
                     String category, String timestamp, UniqueIdentifier linearId) {
        this.amount = amount;
        this.sender = sender;
        this.recipient = recipient;
        this.auditor = auditor;
        this.category = category;
        this.timestamp = timestamp;
        this.linearId = linearId;
    }

    // --- Getters ---

    public long getAmount() {
        return amount;
    }

    public Party getSender() {
        return sender;
    }

    public Party getRecipient() {
        return recipient;
    }

    public Party getAuditor() {
        return auditor;
    }

    public String getCategory() {
        return category;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // --- LinearState ---

    @NotNull
    @Override
    public UniqueIdentifier getLinearId() {
        return linearId;
    }

    /**
     * CRITICAL: The participants list determines who gets a copy of the transaction.
     * Including the auditor here ensures they observe every fund disbursement.
     */
    @NotNull
    @Override
    public List<AbstractParty> getParticipants() {
        return Arrays.asList(sender, recipient, auditor);
    }
}
