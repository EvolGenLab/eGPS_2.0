package egps2.frame.features;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JOptionPane;

import org.apache.commons.io.FileUtils;

import egps2.frame.features.AutoConfigThePropertiesAction.ConfigResetChoice;

/**
 * Isolated unit tests for {@link AutoConfigThePropertiesAction}.
 * Uses temporary directories and never touches the real {@code ~/.egps2/config}.
 */
public final class AutoConfigThePropertiesActionTest {

	public static void main(String[] args) throws Exception {
		testDialogOptionMapping();
		testDialogMessageContainsPathsAndOptions();
		testFirstRunMovesConfigAndCreatesJsonDir();
		testExistingTargetKeepExistingLeavesTargetUntouchedAndDeletesSeed();
		testExistingTargetResetOverwritesTarget();
		testExistingTargetCancelLeavesBothUntouched();
		testSameSourceAndTargetPathDoesNotDeleteItself();
		System.out.println("ALL AutoConfigThePropertiesActionTest CASES PASSED");
	}

	private static void testDialogOptionMapping() {
		require(AutoConfigThePropertiesAction.mapDialogChoice(0) == ConfigResetChoice.KEEP_EXISTING,
				"Option 0 must map to KEEP_EXISTING");
		require(AutoConfigThePropertiesAction.mapDialogChoice(1) == ConfigResetChoice.RESET_WITH_NEW,
				"Option 1 must map to RESET_WITH_NEW");
		require(AutoConfigThePropertiesAction.mapDialogChoice(JOptionPane.CLOSED_OPTION) == ConfigResetChoice.CANCEL,
				"CLOSED_OPTION must map to CANCEL");
	}

	private static void testDialogMessageContainsPathsAndOptions() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-msg-");
		try {
			File source = sandbox.resolve("app/config").toFile();
			File target = sandbox.resolve("home/.egps2/config").toFile();
			String message = AutoConfigThePropertiesAction.buildResetDialogMessage(source, target);

			require(message.contains(target.getAbsolutePath()),
					"Dialog message must include target config absolute path");
			require(message.contains(source.getAbsolutePath()),
					"Dialog message must include bundled config absolute path");
			require(message.contains(AutoConfigThePropertiesAction.OPTION_KEEP_EXISTING),
					"Dialog message must explain Keep Existing option");
			require(message.contains(AutoConfigThePropertiesAction.OPTION_RESET_CONFIG),
					"Dialog message must explain Reset Config option");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void testFirstRunMovesConfigAndCreatesJsonDir() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-first-");
		try {
			Path source = sandbox.resolve("app/config");
			Path target = sandbox.resolve("home/.egps2/config");
			Path jsonDir = target.resolve("jsonData");
			writeText(source.resolve("seed.txt"), "seed-v1");

			AutoConfigThePropertiesAction action = new AutoConfigThePropertiesAction(
					source.toFile(), target.toFile(), jsonDir, () -> {
						throw new AssertionError("Dialog should not be called when target does not exist");
					});
			action.run();

			require(!action.isLaunchCancelled(), "First run should not be cancelled");
			require(!Files.exists(source), "Seed config directory should be moved away on first run");
			require("seed-v1".equals(readText(target.resolve("seed.txt"))),
					"Target config should contain moved seed content");
			require(Files.isDirectory(jsonDir), "jsonData directory should be created");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void testExistingTargetKeepExistingLeavesTargetUntouchedAndDeletesSeed() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-keep-");
		try {
			Path source = sandbox.resolve("app/config");
			Path target = sandbox.resolve("home/.egps2/config");
			Path jsonDir = target.resolve("jsonData");
			writeText(source.resolve("new.txt"), "new-package-config");
			writeText(target.resolve("user.txt"), "existing-user-config");

			AutoConfigThePropertiesAction action = new AutoConfigThePropertiesAction(
					source.toFile(), target.toFile(), jsonDir, () -> ConfigResetChoice.KEEP_EXISTING);
			action.run();

			require(!action.isLaunchCancelled(), "Keep Existing should continue startup");
			require(!Files.exists(source), "Seed config directory should be removed so prompt does not repeat");
			require("existing-user-config".equals(readText(target.resolve("user.txt"))),
					"Existing user config must remain intact");
			require(!Files.exists(target.resolve("new.txt")),
					"New package config must not overwrite existing user config");
			require(Files.isDirectory(jsonDir), "jsonData directory should exist");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void testExistingTargetResetOverwritesTarget() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-reset-");
		try {
			Path source = sandbox.resolve("app/config");
			Path target = sandbox.resolve("home/.egps2/config");
			Path jsonDir = target.resolve("jsonData");
			writeText(source.resolve("new.txt"), "fresh-config");
			writeText(target.resolve("old.txt"), "stale-config");

			AutoConfigThePropertiesAction action = new AutoConfigThePropertiesAction(
					source.toFile(), target.toFile(), jsonDir, () -> ConfigResetChoice.RESET_WITH_NEW);
			action.run();

			require(!action.isLaunchCancelled(), "Reset Config should continue startup");
			require(!Files.exists(source), "Seed config directory should be moved to target");
			require(!Files.exists(target.resolve("old.txt")), "Old user config should be removed on reset");
			require("fresh-config".equals(readText(target.resolve("new.txt"))),
					"Target config should contain new bundled files");
			require(Files.isDirectory(jsonDir), "jsonData directory should be created");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void testExistingTargetCancelLeavesBothUntouched() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-cancel-");
		try {
			Path source = sandbox.resolve("app/config");
			Path target = sandbox.resolve("home/.egps2/config");
			Path jsonDir = target.resolve("jsonData");
			writeText(source.resolve("new.txt"), "new-package-config");
			writeText(target.resolve("user.txt"), "existing-user-config");

			AutoConfigThePropertiesAction action = new AutoConfigThePropertiesAction(
					source.toFile(), target.toFile(), jsonDir, () -> ConfigResetChoice.CANCEL);
			action.run();

			require(action.isLaunchCancelled(), "Cancel must mark launch as cancelled");
			require("new-package-config".equals(readText(source.resolve("new.txt"))),
					"Cancel must leave seed config directory untouched");
			require("existing-user-config".equals(readText(target.resolve("user.txt"))),
					"Cancel must leave existing target directory untouched");
			require(!Files.exists(jsonDir), "Cancel must not create jsonData");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void testSameSourceAndTargetPathDoesNotDeleteItself() throws IOException {
		Path sandbox = Files.createTempDirectory("egps-autoconfig-same-");
		try {
			Path sameDir = sandbox.resolve(".egps2/config");
			Path jsonDir = sameDir.resolve("jsonData");
			writeText(sameDir.resolve("user.txt"), "keep-me");

			AutoConfigThePropertiesAction action = new AutoConfigThePropertiesAction(
					sameDir.toFile(), sameDir.toFile(), jsonDir, () -> {
						throw new AssertionError("Dialog should not be shown when source and target are identical");
					});
			action.run();

			require(!action.isLaunchCancelled(), "Identical path should not cancel launch");
			require("keep-me".equals(readText(sameDir.resolve("user.txt"))),
					"Identical directory must not be deleted");
			require(Files.isDirectory(jsonDir), "jsonData directory should be created");
		} finally {
			FileUtils.deleteQuietly(sandbox.toFile());
		}
	}

	private static void writeText(Path path, String content) throws IOException {
		Files.createDirectories(path.getParent());
		Files.writeString(path, content, StandardCharsets.UTF_8);
	}

	private static String readText(Path path) throws IOException {
		return Files.readString(path, StandardCharsets.UTF_8);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
