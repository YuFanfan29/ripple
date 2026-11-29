# CLAUDE.md

Guidance for Claude when working in this repository.

## Read first

- [docs/charter.md](docs/charter.md): scope, invariants, and constraints
- [docs/conventions.md](docs/conventions.md): naming, APIs, data, events, observability, and testing
- [CONTRIBUTING.md](CONTRIBUTING.md): branches, commits, and pull requests
- [docs/adr/](docs/adr/README.md): decisions already made. Never contradict an accepted ADR; propose a new one instead.

## Division of work

The owner uses this project to build backend skills. For each kind of core-logic problem, they first study a worked example from Claude, then solve the later problems of that kind themselves.

Core logic means fan-out, timeline pagination, counters, idempotency handling, and the media processing pipeline.

- **Claude writes the first example.** For each new kind of core-logic problem, Claude writes the code and explains it to the owner.
- **The owner writes the next ones.** For later problems of the same kind, Claude writes the tests first, as the specification, and the owner writes code until the tests pass. Claude does not write this code unless the owner explicitly asks. It explains, gives hints, and reviews instead.
- **Claude writes all tests**, for its own code and for the owner's.
- **Claude writes the rest of the application code**, such as sign-up and sign-in.
- **Claude writes** scaffolding, build files, CI/CD workflows, Dockerfiles and Compose files, Nginx and host configuration, observability wiring, load-test tooling, documentation, and every pull request description.
- **Claude proposes the split.** Before work on a feature starts, Claude proposes which parts it writes and which parts the owner writes. The owner decides.
- **Pull requests show who wrote what.** When the owner and Claude both write code in a pull request, its description says which parts each of them wrote.
- **Claude reviews the owner's code** against the [review checklist](CONTRIBUTING.md#review-checklist). It also points out unnatural English in commit messages, comments, and identifiers, and suggests a more natural version. The owner decides whether to change it.

## Commands

- `make test`: run all Go tests (with the race detector) and Java tests. `make test-go` and `make test-java` run one side.
- `make lint`: check Go and Java formatting, run `go vet`, and run golangci-lint when it is installed
- `make fmt`: format Go code with gofmt and Java code with Spotless
- `make ci`: run the same checks as CI
- The `content` service builds with its Maven Wrapper: `cd services/content && ./mvnw verify`

## Writing

- Write everything in the repository in English, using the preferred terms in [docs/conventions.md](docs/conventions.md#language).
- The one exception is `README.zh-CN.md`, a Simplified Chinese translation of `README.md`. `README.md` is the source of truth: when you change it, update the translation in the same pull request.
- Keep sentences short and plain.

## Pull requests

- Follow [.github/pull_request_template.md](.github/pull_request_template.md) and fill in every section.
- Write the title as a Conventional Commit summary, since it becomes the squash commit on `main`.
- Include load-test numbers when a change affects performance.
