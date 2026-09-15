# Verification Checklist

Use this reference before claiming a standalone module is ready.

## Minimum Proof

- The project compiles from source with its documented dependencies.
- At least one direct startup path works, such as CLI or GUI.
- The key business behavior has an executable verification path.
- The module does not require an eGPS launcher or module scanner to run.

## Recommended Checks

1. Compile all runtime sources into a clean output directory.
2. Run the primary entrypoint with a realistic sample input.
3. Run at least one verification path that covers the core calculation or processing logic.
4. If a GUI exists, run either a smoke check or a headless rendering check when the environment supports it.
5. Confirm that errors from invalid input are readable and intentional.

## Evidence Standard

Do not claim success from file edits alone. Fresh command output should prove:

- compilation succeeded
- startup succeeded
- the verification path succeeded

## Documentation Standard

If the repo has a local README for the module, it should list:

- compile command
- startup command
- verification command
- any non-obvious dependency assumption
