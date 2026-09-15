# VOICE Validation Checklist

Use this reference before claiming a VOICE adaptation is complete.

## Minimum Proof

- The adapted project compiles against the required eGPS host classes and dependencies.
- VOICE parameters are registered and parse correctly.
- Example text is available and helps users discover the intended input format.
- Execution produces intentional output for valid input.
- Invalid input fails clearly.

## Recommended Checks

1. Compile the VOICE sources and the reused business core together.
2. Verify parameter registration by checking the generated example text or parser configuration.
3. Run at least one successful execution path from VOICE-formatted input.
4. Run at least one invalid-input path and confirm the failure is readable.
5. If the target project requires host startup or packaging, ask for the desired JAR name when project conventions do not already define it.
6. Verify host startup or packaging only after the VOICE behavior itself is already proven.

## Evidence Standard

Do not claim success from inheritance changes alone. Fresh verification should prove:

- the chosen VOICE form compiles
- parameter registration works
- example generation works
- execution works
- packaged artifact naming and contents are correct when packaging is in scope
