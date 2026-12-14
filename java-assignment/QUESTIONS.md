# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
I would first make the persistence approach consistent at the application boundary. Panache active-record calls in StoreResource are simple, while Product uses an injected PanacheRepository and Warehouse exposes a domain port with an adapter. For this codebase I would keep the domain-facing Warehouse port and use injected repositories for Store and Product, moving persistence and transaction decisions out of HTTP resources into small services/use cases where business rules or integrations justify them. This improves test seams and keeps resource classes focused on HTTP mapping without adding abstractions to trivial CRUD. I would also centralize transaction boundaries, avoid redundant persist calls for managed entities, and add migrations instead of relying on drop-and-create outside tests. A later extraction to a shared persistence style should be incremental, guided by use cases and team familiarity.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Generated OpenAPI handlers make the contract explicit and keep server signatures aligned with a published schema; they are useful when multiple teams or clients depend on stable APIs, and can provide generated models and documentation. The trade-offs are build-time complexity, generated code that is harder to navigate, and the risk that the YAML and implementation diverge unless CI checks generation. Handwritten endpoints are quick to read and adapt, but validation, error formats, and documentation can drift and contract changes are easier to miss.

I would use a contract-first spec for the Warehouse API because the assignment already defines a generated contract and its lifecycle operations benefit from explicit status codes and schemas. For Store and Product I would either add specs when they become externally consumed or remain handwritten while they are internal and small, but still publish/validate their contracts and apply common validation and error conventions. In either case I would generate or validate in CI, review compatibility changes, and keep business logic outside generated resource code.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would prioritize tests around business rules and failure modes: unit tests for location resolution and warehouse create/replace/archive validation, repository integration tests for active-versus-archived queries and transaction behavior, and a small number of endpoint tests for status codes, serialization, and seeded workflows. The store after-commit behavior deserves a test proving a rollback does not call the legacy gateway and a successful commit does. Bonus association limits should have boundary tests at and above each maximum.

I would keep fast unit tests on every change and run database-backed tests in CI using an isolated test datasource. Coverage is a useful signal, not a substitute for asserting behavior; the gate should initially target meaningful line coverage and avoid excluding business code to inflate results. Reports should be reviewed for untested branches in validation, and flaky or slow integration tests should be kept small and deterministic. Over time I would add regression tests for production defects, contract checks for generated API changes, and track coverage trends while keeping the threshold maintainable.
```
