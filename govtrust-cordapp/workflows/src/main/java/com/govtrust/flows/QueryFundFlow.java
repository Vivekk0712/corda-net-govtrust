package com.govtrust.flows;

import com.govtrust.states.FundState;
import net.corda.core.contracts.StateAndRef;
import net.corda.core.flows.FlowLogic;
import net.corda.core.flows.StartableByRPC;

import java.util.List;

/**
 * QueryFundFlow: Read-only vault query to list all FundState entries.
 * Callable via RPC from the Spring Boot middleware.
 */
@StartableByRPC
public class QueryFundFlow extends FlowLogic<List<StateAndRef<FundState>>> {

    @Override
    public List<StateAndRef<FundState>> call() {
        return getServiceHub().getVaultService().queryBy(FundState.class).getStates();
    }
}
