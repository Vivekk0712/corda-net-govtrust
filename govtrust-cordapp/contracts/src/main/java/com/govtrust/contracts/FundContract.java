package com.govtrust.contracts;

import com.govtrust.states.FundState;
import net.corda.core.contracts.CommandData;
import net.corda.core.contracts.CommandWithParties;
import net.corda.core.contracts.Contract;
import net.corda.core.transactions.LedgerTransaction;
import org.jetbrains.annotations.NotNull;

import static net.corda.core.contracts.ContractsDSL.requireSingleCommand;
import static net.corda.core.contracts.ContractsDSL.requireThat;

/**
 * FundContract enforces the business rules for government fund disbursements.
 * This is deterministic JVM bytecode that verifies every transaction is structurally valid.
 *
 * Rules:
 * 1. Amount must be greater than 0
 * 2. Sender cannot be the same as the recipient
 * 3. The transaction must have the sender's cryptographic signature
 * 4. Exactly 0 inputs and 1 output for issuance (Create command)
 */
public class FundContract implements Contract {

    public static final String ID = "com.govtrust.contracts.FundContract";

    @Override
    public void verify(@NotNull LedgerTransaction tx) throws IllegalArgumentException {
        CommandWithParties<Commands> command = requireSingleCommand(tx.getCommands(), Commands.class);

        if (command.getValue() instanceof Commands.Create) {
            requireThat(require -> {
                // Shape constraints
                require.using("No inputs should be consumed when issuing a fund disbursement.",
                        tx.getInputs().isEmpty());
                require.using("Only one output state should be created.",
                        tx.getOutputs().size() == 1);

                // Content constraints
                FundState output = tx.outputsOfType(FundState.class).get(0);
                require.using("The disbursement amount must be positive.",
                        output.getAmount() > 0);
                require.using("The sender and recipient cannot be the same entity.",
                        !output.getSender().equals(output.getRecipient()));
                require.using("The category must not be empty.",
                        output.getCategory() != null && !output.getCategory().isEmpty());

                // Signer constraints
                require.using("The sender (Treasury) must be a required signer.",
                        command.getSigners().contains(output.getSender().getOwningKey()));

                return null;
            });
        } else {
            throw new IllegalArgumentException("Unrecognised command: " + command.getValue());
        }
    }

    /**
     * Commands define the type of transaction being performed.
     * Currently only supports 'Create' for fund disbursement issuance.
     */
    public interface Commands extends CommandData {
        class Create implements Commands {}
    }
}
