# Standalone Module Shape

Use this reference when deciding how to structure a directly runnable Java module.

## Goal

The module should prove the business behavior without any eGPS host coupling. A later adapter should be able to wrap it instead of replacing it.

## Recommended Layout

- `core/`: domain models, algorithms, validation, orchestration services
- `cli/`: command-line entrypoints and argument parsing
- `app/` or `ui/`: GUI entrypoints and panels if the module needs a desktop interface
- `test/`: lightweight verification code, often `main`-based in small tutorial projects

The exact package names can differ. The important rule is that the business core does not depend on the UI or host layer.

## Dependency Policy

- `dependency-egps` jars are allowed if they help reuse common utilities.
- User-added dependencies are allowed when they solve a real need.
- Keep the dependency surface explicit. Do not assume the user wants every eGPS jar.
- Avoid binding the core layer to host-only APIs if an ordinary Java type or interface would work.

For reusable eGPS utilities, inspect sibling `egps-base/src/main/java` and its Maven dependency declarations. It is a Java 25 library containing CLI and small GUI tools, not the Swing host. Host interfaces live in `egps-shell`; a standalone tool need not depend on them. Follow the selected project's test setup: this tutorial uses plain `main` checks, while `egps-base` uses JUnit Jupiter.

## Design Rules

- Put normalization and validation close to the business core.
- Keep startup code thin. Entry classes should assemble services, not contain business logic.
- Prefer one clear runnable path before adding multiple frontends.
- If both CLI and GUI exist, they should call the same service layer.
- When possible, make error messages user-visible and deterministic so later tests can assert on them.

## Portability Check

Before moving on, confirm that a future builtin adapter could reuse the core layer with minimal changes. If the answer is no, the boundaries are still wrong.
