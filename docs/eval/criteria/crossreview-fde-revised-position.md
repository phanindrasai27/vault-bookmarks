# Cross-review: the revised FDE position

Adversary lane. 2026-12-23. Requested: break the revised position or say plainly that I cannot and name
the residual gap. I checked the named tools at their own registries and docs rather than trusting the
summaries.

**Verdict: I cannot break the claim that the lane is unoccupied. I can break its shape, and I can break
the survey it rests on.** Two of its three items are occupied as capabilities, the third is occupied as a
product at rule granularity, and the evidence pack is a crowded category rather than an empty one. What
survives is a single join, and it survives as a service rather than as a product.

## 1. The survey is name-level, and three of fourteen names are wrong

The retraction's authority rests on a list. Three entries on that list do not say what the list says.

| named | what it actually is | evidence |
| --- | --- | --- |
| `verify` | "A painless assertion and validation library for Python", by Derrick Gilland, MIT, 11 releases from 2015-05-08 to 2017-05-09. Not agent verification of any kind. | `https://pypi.org/pypi/verify/json` |
| `truecall` | npm package, created 2026-06-22, one version 0.1.0, **unpublished** 2026-06-23. It no longer exists. | `https://registry.npmjs.org/truecall` |
| `agent-outcome` | Not on PyPI. It is npm: "HTTP 200 is not proof the email sent", v0.1.0, MIT, created 2026-08-24, 9 weekly downloads, 0 dependents, one package inside `AaronDai23/agent-latch`. | `https://registry.npmjs.org/agent-outcome` |

So "mostly PyPI, MIT or Apache" is wrong for one of them, and the list contains one dead package and one
misidentification. The substance of the retraction survives, because the rest are real and do what the
list says: `verilays` (checks the database against the agent's claim), `nabit` ("nab your agent's silent
failures", 10 releases), `worldstate-check` (deterministic postcondition verification, 4 releases),
`afterstate` (external-state invariant testing), `agent-diff`, `agentskeptic` (verification kernel), and
the judge-calibration group `judgeproof` (6 releases, Dec 2026), `judge-calibrate`, `judgegate`,
`llm-judge-agreement`, `evalsi` (6 releases). Every one was created between 2026-07 and 2026-12, most
have one to ten releases, and the ones I can see are single-author alpha or beta.

The correct form of the retraction is narrower than the one given: **six to eight single-author alpha
packages check agent claims against real system state, and none of them has adoption.** That is still
enough to kill "nothing decides pass/fail on the system of record", but it is not a market. It is a
stampede of prototypes, which is a different and more useful signal: the capability is obvious to many
people at once and nobody has landed it.

## 2. Item one, the process model from an SOP, is partly occupied

`rishabguptaa-lab/sopspec` (MIT, created 2026-09-15, 1 star, 5 commits, one contributor): "Compile
business SOPs into executable compliance tests for AI agents." It ingests PDF, DOCX, Markdown and text
SOPs, compiles them into editable rules under a versioned rule contract, generates adversarial scenarios,
evaluates transcripts, and "produces reproducible evidence that can block an unsafe deployment", with a
`report.html`, a GitHub Action and a non-zero exit on a critical rule failure.
`https://github.com/rishabguptaa-lab/sopspec`

It does rules, not a process model. There is no branch structure, no coverage accounting and no gold
states. But the step "read one customer's SOP and emit a machine-checkable artifact plus an evidence
report" is already built, by one person, in September. So the position cannot claim the SOP side of item
one as empty. What is empty is the branch-complete model with gold states.

## 3. Item two, coverage accounting, is occupied as a capability in three places

- **GraphWalker** (open source, Rust, CLI, REST, WebSocket, MCP server): a model as a directed graph, path
  generators including A* and Chinese Postman, and stop conditions on **edge or vertex coverage** and
  **requirement coverage**, with seeds for deterministic replay. Branch coverage over a process model is
  a commodity binary. `https://graphwalker.github.io/`
- **Celonis conformance checker**: a reference process model against the process discovered from the
  customer's own data, reporting the percentage of conforming cases, the violations, an allow list, the
  KPI effect of each violation, and the trend. That is process-level conformance coverage computed from
  the system of record, with a violation record attached. `https://help.celonis.com/cpm47/en/conformance-checker`
- **Model-based testing's commercial lineage**: Conformiq Creator and Designer, Smartesting CertifyIt
  (ICST 2013), and the 2013-era work on generating test cases from business process models. Model to
  branch-complete cases is a fifteen-year-old commercial field, not an opening.

What none of them does is derive the model from a document. All three take the model as given. So item two
is unoccupied only in the narrow sense of "coverage of acceptance criteria derived from a document", which
is a restatement of the join rather than a separate opening.

## 4. Item three, the signable evidence pack, is a crowded category

- **HaltState** sells "signed Proof Packs": request, authority, outcome, exported for an auditor to verify
  independently. `https://haltstate.ai/proof-packs/`
- **Microsoft's agenticai-design-patterns** ships an "Evidence Ledger and Run Certificate": an
  append-only hash-chained ledger plus a signed certificate binding the ledger head hash and entry count.
  `https://github.com/microsoft/agenticai-design-patterns/blob/main/assets/orchestration-and-workflows/evidence-ledger-and-run-certificate/README.md`
- Praesidia (append-only hash-chained proof), Tracelane (hash-chained ledger plus an open-source verifier),
  Proofpane (tamper-evident evidence model), Astralyx (evidence packs and retention).
- SOPSpec already emits a rule-versioned evidence report with a CI gate.

The one part of the retraction that checks out at the record level is the incumbents. ServiceNow ATF has
assert types, Test Results records and Step Results records, which is record-level assertion with the
evidence stored in the system of record. `https://www.servicenow.com/docs/r/application-development/automated-test-framework-atf/atf-test-results-record.html`

So "an assembled signable evidence pack" is not an opening. A pack with process-branch-complete
acceptance results inside it might be, but the pack itself is table stakes and at least two vendors give
it away as a feature.

## 5. Is the process-model step trivial? No, and that is the argument against the position

The position's escape clause is "unless the process model is where the real work sits". Tested, it holds:
model-based testing's documented bottleneck is model authoring, Smartesting's product is essentially the
modelling, and the state of the practice in writing acceptance criteria says a human must resolve policy
and scope. The step is real work.

That is also why it will not be a product. The work is per customer, it does not accumulate across
customers, and its output is a document a human has to defend in a review. A tool can speed it. Nothing
in the three items makes it repeatable, and repeatability is the only thing that would make the lane a
product rather than a consultancy with software in it.

So the position is caught by its own escape clause: the part that is unoccupied is unoccupied because it
is labour, and the parts that are labour-free are already occupied. Both halves of its dilemma are true
at once.

## 6. What would change my mind

- A tool that takes one customer's SOP and emits a branch-complete, executable process model with gold
  states, verified against their system of record. I looked for this and did not find it; SOPSpec is the
  closest and stops at flat rules. If it exists, the lane is closed.
- Evidence that the modelling step can be done once per domain rather than once per customer, that is,
  that two customers in the same vertical share enough of the model that the second engagement costs a
  fraction of the first. If that holds, the labour argument fails and the lane is a product.
- Evidence that a named incumbent already ingests customer documents to author its model. Celonis
  discovers from logs, not from documents, and the MBT vendors take the model as given. If either has
  shipped document ingestion, item one closes and the position loses its last leg.

## 7. The residual gap, in one sentence

Nobody turns one customer's SOP into a branch-complete, machine-checkable process model with gold states
that a verifier can execute against their system of record, and the reason nobody has is that the model
is authored per customer by a person.
