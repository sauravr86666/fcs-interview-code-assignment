# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
Before setting scope, I would establish the cost model (direct vs. shared costs, cash vs. accrual, and the required unit of analysis), the systems that own each cost, and the decisions the reporting must support. I would confirm whether the desired view is per order, unit, product, store, warehouse, route, or all of these, and agree allocation rules with Finance and Operations.

Labor is difficult to allocate when teams serve multiple activities or locations; inventory costs depend on valuation policy and timing; transportation costs mix fixed route costs with variable distance, weight, and stop costs; and overhead allocation can distort comparisons. I would ask how indirect costs are currently allocated, how returns, shrinkage, idle capacity, shared labor, and inter-warehouse transfers are represented, and how frequently decisions need refreshed figures. Each cost should have a source, effective time, currency, allocation driver, and traceable adjustment history. I would start with a reconciled pilot for a small set of sites and compare its allocations with Finance's ledger before broad rollout.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
I would first clarify the target: reduce cost per order, total spend, or both, while protecting agreed service measures such as delivery promise, fill rate, and damage rate. Candidate actions include better inventory placement, consolidating low-volume routes, improving warehouse labor scheduling and slotting, reducing avoidable transfers, adjusting safety stock, and renegotiating carrier or supplier terms. Savings should be measured net of implementation and transition costs.

I would establish a baseline segmented by site, channel, product class, and service level, then rank opportunities by expected net savings, confidence, lead time, operational risk, and reversibility. I would test high-potential operational changes in a controlled pilot with explicit guardrails and a comparison group where practical. Operations and Finance would agree the measurement window and attribution rules in advance; successful changes would be rolled out gradually, monitored for service regressions, and revisited as volume and seasonality change. Key questions include which service commitments are non-negotiable, what constraints limit site or carrier changes, and whether savings must appear in cash, accounting cost, or capacity released.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
The cost tool should reconcile operational activity with the financial source of truth, reduce manual re-entry, and make timely cost variances visible to teams that can act on them. Integration can support actual-versus-budget reporting, faster close, traceable allocations, and consistent forecasts. The finance system should remain authoritative for posted actuals; operational systems should supply drivers such as hours, units, routes, and inventory movements.

Before design I would identify the ledger, procurement, payroll, and logistics systems; their owners; identifiers and chart-of-account mappings; latency requirements; and which records need correction or replay. I would define versioned contracts, idempotency keys, validation and reconciliation totals, retry and dead-letter handling, and monitoring for freshness and missing data. A staged integration should begin read-only, reconcile by period/site/account against the ledger, and document ownership for discrepancies. I would ask what “real time” means for each decision, how late adjustments are handled, and what access controls and audit evidence Finance requires.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
Budgeting and forecasting help Operations plan labor, capacity, inventory, and transport before demand changes become service failures or excess spend. A useful model should distinguish fixed, variable, and step costs; identify cost drivers; and make assumptions and uncertainty visible rather than presenting a single false-precision number.

I would gather historical actuals and operational drivers at a consistent site/product/time granularity, then account for volume forecasts, seasonality, promotions, wage and carrier rates, planned capacity, inflation, and known network changes. The system should support a baseline, named scenarios, rolling forecasts, approval and version history, and variance explanations linked to source data. I would validate forecasts against backtests and track bias and error by horizon and segment. Before scope, I would clarify planning cadence, accountable budget owners, forecast horizon, required scenario decisions, and how Finance reconciles forecast versions with the ledger.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
Replacement must preserve the old warehouse's identity and cost history while giving the new operation a clean, separately measurable start. Reusing the business unit code is a continuity key for the area, but it must not overwrite the old record or make prior costs appear to belong to the new facility. The old warehouse should be closed with an effective timestamp; the new record should have its own creation/effective date and retain an explicit relationship to the replaced record or replacement event.

I would plan for one-time transition costs (lease exit, relocation, duplicate running, training, inventory transfer, and downtime), a ramp-up curve, and any temporary service impact. Budgets should show historical actuals, transition spend, and the new warehouse's steady-state plan separately, with a documented bridge between them. Controls should reconcile costs by warehouse instance as well as business unit and period, with approval thresholds and audit trails. I would ask who owns the transition budget, what period old and new sites overlap, which assets and stock move, and how Finance wants stranded costs and shared costs allocated.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
