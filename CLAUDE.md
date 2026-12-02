# Trading-Lab: start here

Spring Boot microservices learning project. Notes are in `docs/notes/`. **Read only the file for the topic**; check the code for anything not written there.

| File | Topic |
|---|---|
| `01-project-overview.md` | Modules, ports, databases, topics |
| `02-error-handling-status.md` | Steps 1–10 and the **current step** |
| `03-error-handling-design.md` | Classes and rules of Steps 1–5 |
| `04-step6-feign.md` | Step 6: Feign error decoder |
| `05-local-environment.md` | Docker, Postgres, `application-local.yaml`, start order |
| `06-testing-postman.md` | Manual test requests and the expected codes |
| `07-known-issues.md` | Bugs, clean-ups, parked ideas |
| `08-decisions.md` | Design decisions and why |
| `09-patterns-adapter-autoconfig.md` | Adapter, ACL, auto-config |

## How the user works
- They build the code; explain a step when asked, and write code only on request.
- **Only code the current step needs.** Nothing written "for later".
- Keep it simple, with clean code and SOLID. Name the pattern or principle each class follows, and why.
- Short answers. Commit and push only on request (with the Co-Authored-By line).
- Never commit secrets (`application-local.yaml` is gitignored).
- When a step finishes, update `02` and the Claude Doc "Error Handling (trading-common)" tab.
