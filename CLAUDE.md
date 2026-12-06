# Trading-Lab: start here

Spring Boot microservices learning project. Notes: `docs/notes/`. **Read only the topic's file**; check the code for the rest.

| File | Topic |
|---|---|
| `01-project-overview.md` | Modules, ports, DBs, topics |
| `02-error-handling-status.md` | Steps 1–10, **current step** |
| `03-error-handling-design.md` | Steps 1–5 classes and rules |
| `04-step6-feign.md` | Step 6: Feign error decoder |
| `05-local-environment.md` | Docker, Postgres, config |
| `06-testing-postman.md` | Manual tests |
| `07-known-issues.md` | Bugs, clean-ups, parked ideas |
| `08-decisions.md` | Design decisions and why |
| `09-patterns-adapter-autoconfig.md` | Adapter, auto-config |
| `10-step7-kafka-ticket.md` | Step 7 ticket |
| `11-kafka-concepts-qa.md` | Kafka concepts, Q&A |
| `12-step7-strategy-autoconfig.md` | Strategy, auto-config rule |
| `13-step8-gateway-errors.md` | Step 8: gateway errors |

## How the user works
- They build the code; explain steps, write code only on request.
- **Only code the current step needs.** Nothing written "for later".
- Simple, clean code, SOLID. Name each class's pattern and why.
- Short answers. Commit and push only on request (with the Co-Authored-By line).
- Never commit secrets (`application-local.yaml` is gitignored).
- When a step finishes, update `02` and the Claude Doc "Error Handling (trading-common)" tab.
