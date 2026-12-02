# Trading-Lab: start here

Spring Boot microservices learning project. Notes: `docs/notes/`. **Read only the topic's file**; check the code for the rest.

| File | Topic |
|---|---|
| `01-project-overview.md` | Modules, ports, databases, topics |
| `02-error-handling-status.md` | Steps 1–10 and the **current step** |
| `03-error-handling-design.md` | Classes and rules of Steps 1–5 |
| `04-step6-feign.md` | Step 6: Feign error decoder |
| `05-local-environment.md` | Docker, Postgres, local config |
| `06-testing-postman.md` | Manual tests, expected codes |
| `07-known-issues.md` | Bugs, clean-ups, parked ideas |
| `08-decisions.md` | Design decisions and why |
| `09-patterns-adapter-autoconfig.md` | Adapter, ACL, auto-config |
| `10-step7-kafka-ticket.md` | Step 7 ticket: retries + DLT |
| `11-kafka-concepts-qa.md` | Topic, partition, idempotency, Q&A |

## How the user works
- They build the code; explain steps, write code only on request.
- **Only code the current step needs.** Nothing written "for later".
- Simple, clean code, SOLID. Name each class's pattern and why.
- Short answers. Commit and push only on request (with the Co-Authored-By line).
- Never commit secrets (`application-local.yaml` is gitignored).
- When a step finishes, update `02` and the Claude Doc "Error Handling (trading-common)" tab.
