package com.govtrust.flows;

import co.paralleluniverse.fibers.Suspendable;
import com.govtrust.contracts.FundContract;
import com.govtrust.states.FundState;
import net.corda.core.contracts.Command;
import net.corda.core.contracts.UniqueIdentifier;
import net.corda.core.flows.*;
import net.corda.core.identity.Party;
import net.corda.core.transactions.SignedTransaction;
import net.corda.core.transactions.TransactionBuilder;
import net.corda.core.utilities.ProgressTracker;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * IssueFundFlow: Initiates a government fund disbursement on the Corda ledger.
 *
 * Flow sequence:
 * 1. Treasury builds the transaction with FundState
 * 2. Treasury signs (only required signer)
 * 3. FinalityFlow distributes to Vendor + Auditor (as participants)
 *
 * The Auditor receives every transaction as a passive observer.
 * The Vendor auto-signs via the Responder flow.
 */
public class IssueFundFlow {

    @InitiatingFlow
    @StartableByRPC
    public static class Initiator extends FlowLogic<SignedTransaction> {

        private final long amount;
        private final Party recipient;
        private final String category;

        // Progress tracker for UI feedback
        private final ProgressTracker.Step GENERATING = new ProgressTracker.Step("Generating transaction...");
        private final ProgressTracker.Step VERIFYING = new ProgressTracker.Step("Verifying contract constraints...");
        private final ProgressTracker.Step SIGNING = new ProgressTracker.Step("Signing transaction with Treasury key...");
        private final ProgressTracker.Step FINALISING = new ProgressTracker.Step("Finalising transaction...") {
            @Override
            public ProgressTracker childProgressTracker() {
                return FinalityFlow.Companion.tracker();
            }
        };

        private final ProgressTracker progressTracker = new ProgressTracker(GENERATING, VERIFYING, SIGNING, FINALISING);

        public Initiator(long amount, Party recipient, String category) {
            this.amount = amount;
            this.recipient = recipient;
            this.category = category;
        }

        @Override
        public ProgressTracker getProgressTracker() {
            return progressTracker;
        }

        @Override
        @Suspendable
        public SignedTransaction call() throws FlowException {

            // --- Step 1: Look up the Auditor node from the network map ---
            Party auditor = null;
            for (Party party : getServiceHub().getNetworkMapCache().getAllNodes().stream()
                    .flatMap(nodeInfo -> nodeInfo.getLegalIdentities().stream())
                    .toList()) {
                if (party.getName().getOrganisation().equals("Auditor")) {
                    auditor = party;
                    break;
                }
            }
            if (auditor == null) {
                throw new FlowException("Auditor node not found on the network.");
            }

            // --- Step 2: Get the notary ---
            Party notary = getServiceHub().getNetworkMapCache().getNotaryIdentities().get(0);

            // --- Step 3: Build the transaction ---
            progressTracker.setCurrentStep(GENERATING);

            FundState fundState = new FundState(
                    amount,
                    getOurIdentity(),   // sender = Treasury
                    recipient,          // recipient = Vendor
                    auditor,            // auditor = Observer
                    category,
                    Instant.now().toString(),
                    new UniqueIdentifier()
            );

            // Only Treasury needs to sign (as per contract rules)
            Command<FundContract.Commands.Create> command = new Command<>(
                    new FundContract.Commands.Create(),
                    Collections.singletonList(getOurIdentity().getOwningKey())
            );

            TransactionBuilder txBuilder = new TransactionBuilder(notary)
                    .addOutputState(fundState, FundContract.ID)
                    .addCommand(command);

            // --- Step 4: Verify the transaction ---
            progressTracker.setCurrentStep(VERIFYING);
            txBuilder.verify(getServiceHub());

            // --- Step 5: Sign the transaction ---
            progressTracker.setCurrentStep(SIGNING);
            SignedTransaction signedTx = getServiceHub().signInitialTransaction(txBuilder);

            // --- Step 6: Finalize — distribute to Vendor and Auditor ---
            progressTracker.setCurrentStep(FINALISING);

            FlowSession recipientSession = initiateFlow(recipient);
            FlowSession auditorSession = initiateFlow(auditor);

            List<FlowSession> sessions = Arrays.asList(recipientSession, auditorSession);

            return subFlow(new FinalityFlow(signedTx, sessions));
        }
    }

    /**
     * Responder flow: Auto-accepts and records the finalized transaction.
     * Used by both Vendor and Auditor nodes.
     */
    @InitiatedBy(Initiator.class)
    public static class Responder extends FlowLogic<SignedTransaction> {

        private final FlowSession counterpartySession;

        public Responder(FlowSession counterpartySession) {
            this.counterpartySession = counterpartySession;
        }

        @Override
        @Suspendable
        public SignedTransaction call() throws FlowException {
            return subFlow(new ReceiveFinalityFlow(counterpartySession));
        }
    }
}
