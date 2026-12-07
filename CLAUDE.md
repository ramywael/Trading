# Trading-Lab: start here

Spring Boot microservices. Notes: `docs/notes/`. **Read only the topic's file**; check the code for the rest.

| File | Topic |
|---|---|
| `01-project-overview.md` | Modules, ports, topics |
| `02-error-handling-status.md` | Steps, **current step** |
| `03-error-handling-design.md` | Design |
| `04-step6-feign.md` | Feign decoder |
| `05-local-environment.md` | Setup |
| `06-testing-postman.md` | Tests |
| `07-known-issues.md` | Bugs, to-dos |
| `08-decisions.md` | Decisions |
| `09-patterns-adapter-autoconfig.md` | Adapter |
| `10-step7-kafka-ticket.md` | Step 7 |
| `11-kafka-concepts-qa.md` | Kafka Q&A |
| `12-step7-strategy-autoconfig.md` | Strategy |
| `13-step8-gateway-errors.md` | Gateway |
| `14-tl9-dependency-down-ticket.md` | TL-9 |
| `15-tl10-idempotent-consumer-ticket.md` | TL-10 |
| `16-tl11-saga-ticket.md` | TL-11 Saga |
| `17-tl11a-outbox-ticket.md` | TL-11A Outbox |
| `18-tl11b-sell-reorder-ticket.md` | TL-11B SELL |

## How the user works
- They build the code; explain steps, write code only on request.
- **Only code the current step needs.** Nothing written "for later".
- Simple, clean code, SOLID. Name each class's pattern and why.
- Short answers. Commit, push only on request (with the Co-Authored-By line).
- Never commit secrets (`application-local.yaml` is gitignored).
- When a step finishes, update `02` and the Claude Doc "Error Handling (trading-common)" tab.
