# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Use the Maven wrapper. Requires JDK 25.

```bash
./mvnw clean package                 # build the executable jar and run tests
./mvnw spring-boot:run               # run the app
./mvnw test                          # run all tests
./mvnw test -Dtest=Connect3dApplicationTests                # one test class
./mvnw test -Dtest=Connect3dApplicationTests#contextLoads   # one test method
```

No linter or formatter is configured. Java sources and `pom.xml` are indented with tabs.

## Current state

This is a freshly generated Spring Boot 4.2 project with no domain code yet: only the entry point (`Application`) and a context-load test. Update this file with the architecture once there is one.

- The only runtime dependency is the plain `spring-boot-starter`. There is no web starter, so the app starts its context and exits immediately; that is expected, not a failure. Adding HTTP endpoints or persistence means adding the relevant starter to `pom.xml` first.
- The empty `<licenses>`, `<developers>` and `<scm>` elements in `pom.xml` are intentional: they stop those values being inherited from the Spring Boot parent POM.

## Agent skills

### Issue tracker

Issues and specs are local markdown files under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

The five default roles: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `CONTEXT.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
