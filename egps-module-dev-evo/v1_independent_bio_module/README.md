# v1_independent_bio_module

`v1_independent_bio_module` is a minimal bare Java 25 + Swing peptide / protein property calculator.

It is the independent baseline for this repository's four integration stages and has no eGPS dependency. Use native JDK 25. On Linux/macOS, run `bash build.sh v1 compile` or `bash build.sh v1 test` from the repository root, in Bash or Zsh; PowerShell is not needed. The manual compile example below uses Windows PowerShell 7. Run the remaining Java commands from this stage directory; they also work in Bash/Zsh.

## Features

- 2 property algorithms
  - `Molecular Weight`
  - `GRAVY (Hydrophobicity)`
- 1 CLI entry
- 1 Swing GUI entry
- 3 plain `main`-based verification paths
  - algorithm unit test
  - headed GUI smoke test
  - headless PNG render test

## Compile

```powershell
$files = Get-ChildItem -Recurse -Filter *.java ./src | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -d ./out $files
```

## Run the CLI

```powershell
java -cp ./out cli.PeptidePropertyCli --algorithm mw --sequence "ACDE"
java -cp ./out cli.PeptidePropertyCli --algorithm gravy --sequence "VVVV"
```

## Run the GUI

```powershell
java -cp ./out app.PeptidePropertyCalculatorApp
```

## Run tests

```powershell
java -cp ./out test.AlgorithmUnitTestMain
java -cp ./out test.HeadedSmokeTestMain
java -cp ./out test.HeadlessPngRenderTestMain
```

## Input rules

- whitespace is ignored
- sequence is uppercased automatically
- only the 20 canonical amino acids are accepted:
  - `ACDEFGHIKLMNPQRSTVWY`

## Output artifact

`HeadlessPngRenderTestMain` writes:

- `output/headless-peptide-property-panel.png`
