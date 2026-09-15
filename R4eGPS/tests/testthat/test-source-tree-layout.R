test_that("source tree layout resolves from the shell output directory", {
  repoRoot <- tempfile("egps-source-tree-")
  dir.create(repoRoot)
  repoRoot <- normalizePath(repoRoot, winslash = "/", mustWork = TRUE)

  modules <- c("egps-shell", "egps-pathway.evol.browser")
  for (module in modules) {
    dir.create(file.path(repoRoot, module, "out", "production", module), recursive = TRUE)
    dependencyDir <- file.path(repoRoot, module, "dependency-egps")
    dir.create(dependencyDir)
    file.create(file.path(dependencyDir, "fixture.jar"))
  }
  argsPath <- file.path(repoRoot, "egps-shell", "eGPS.args")
  writeLines(c("# JVM options", "", "-Xmx1g"), argsPath)

  layout <- R4eGPS:::.resolveRuntimeLayout(file.path(repoRoot, "egps-shell", "out"))

  expect_identical(layout$kind, "source_tree")
  expect_identical(layout$root, repoRoot)
  expect_identical(layout$argsPath, argsPath)
  expect_true(is.na(layout$bundledJvmPath))
  expect_identical(unname(R4eGPS:::.parseEGPSArgs(repoRoot)), "-Xmx1g")
  for (module in modules) {
    expect_true(file.path(repoRoot, module, "out", "production", module) %in% layout$classPathEntries)
    expect_true(file.path(repoRoot, module, "dependency-egps", "fixture.jar") %in% layout$classPathEntries)
  }
})
