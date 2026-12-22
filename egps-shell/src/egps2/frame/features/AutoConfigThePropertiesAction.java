package egps2.frame.features;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Supplier;

import javax.swing.JOptionPane;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import egps2.utils.common.util.EGPSShellIcons;
import egps2.EGPSProperties;

/**
 * 自动配置属性功能类，负责首次启动时或配置导入时的自动配置初始化。
 * Auto-configuration properties feature class responsible for automatic configuration initialization on first launch or configuration import.
 *
 * <p>此类实现{@link Runnable}接口，提供配置文件的自动安装和管理功能。
 * This class implements {@link Runnable} interface, providing automatic installation and management functionality for configuration files.
 *
 * <p><strong>核心功能：</strong>
 * Core functionality:
 * <ul>
 *   <li>首次启动时创建配置目录 - Create configuration directory on first launch</li>
 *   <li>导入配置文件到用户目录 - Import configuration files to user directory</li>
 *   <li>处理配置重置和覆盖 - Handle configuration reset and override</li>
 *   <li>自动创建必要的工作目录 - Automatically create necessary working directories</li>
 * </ul>
 *
 * <p><strong>配置流程：</strong>
 * Configuration flow:
 * <ol>
 *   <li>检查用户配置目录是否存在 - Check if user configuration directory exists</li>
 *   <li>若不存在，直接创建并导入配置 - If not exists, create and import configuration directly</li>
 *   <li>若已存在，询问用户保留现有配置或重置配置 - If exists, ask user whether to keep existing or reset configuration</li>
 *   <li>根据用户选择覆盖、清理临时模板或取消启动 - Overwrite, clean up seed template, or cancel startup per user choice</li>
 *   <li>创建必要的工作目录 - Create necessary working directories</li>
 * </ol>
 *
 * @see Runnable
 * @see EGPSProperties
 * @author eGPS Dev Team
 * @since 2.1
 */
public class AutoConfigThePropertiesAction implements Runnable {

	private static final Logger logger = LoggerFactory.getLogger(AutoConfigThePropertiesAction.class);

	static final String OPTION_KEEP_EXISTING = "Keep Existing (Recommended)";
	static final String OPTION_RESET_CONFIG = "Reset Config";

	public enum ConfigResetChoice {
		/** Keep existing user-home configuration and remove the bundled seed config directory. */
		KEEP_EXISTING,
		/** Replace existing user-home configuration with the bundled config directory. */
		RESET_WITH_NEW,
		/** User closed the confirmation dialog; leave both directories untouched and cancel startup. */
		CANCEL
	}

	private final File softwareConfig;
	private final File targetConfigDir;
	private final Path jsonDirPath;
	private final Supplier<ConfigResetChoice> resetChoiceSupplier;
	private boolean launchCancelled = false;

	public AutoConfigThePropertiesAction(File file) {
		this(file, new File(EGPSProperties.PROPERTIES_DIR), Paths.get(EGPSProperties.JSON_DIR), null);
	}

	AutoConfigThePropertiesAction(File softwareConfig, File targetConfigDir, Path jsonDirPath,
			Supplier<ConfigResetChoice> resetChoiceSupplier) {
		this.softwareConfig = softwareConfig;
		this.targetConfigDir = targetConfigDir;
		this.jsonDirPath = jsonDirPath;
		this.resetChoiceSupplier = resetChoiceSupplier;
	}

	public boolean isLaunchCancelled() {
		return launchCancelled;
	}

	@Override
	public void run() {
		launchCancelled = false;
		try {
			if (isSamePath(softwareConfig, targetConfigDir)) {
				logger.info("Software config directory is already the target config directory: {}",
						targetConfigDir.getAbsolutePath());
			} else if (targetConfigDir.exists()) {
				ConfigResetChoice choice = resolveResetChoice();
				if (choice == ConfigResetChoice.RESET_WITH_NEW) {
					logger.info("Resetting user configuration directory {} with bundled config {}",
							targetConfigDir.getAbsolutePath(), softwareConfig.getAbsolutePath());
					FileUtils.forceDelete(targetConfigDir);
					FileUtils.moveDirectory(softwareConfig, targetConfigDir);
				} else if (choice == ConfigResetChoice.KEEP_EXISTING) {
					logger.info("Keeping existing user configuration directory {} and removing seed config {}",
							targetConfigDir.getAbsolutePath(), softwareConfig.getAbsolutePath());
					if (!FileUtils.deleteQuietly(softwareConfig) && softwareConfig.exists()) {
						logger.warn("Unable to remove temporary seed config directory: {}",
								softwareConfig.getAbsolutePath());
					}
				} else {
					logger.info("Configuration dialog cancelled by user; leaving both directories unchanged.");
					launchCancelled = true;
					return;
				}
			} else {
				logger.info("Initializing user configuration directory {} from {}",
						targetConfigDir.getAbsolutePath(), softwareConfig.getAbsolutePath());
				FileUtils.moveDirectory(softwareConfig, targetConfigDir);
			}

			if (Files.notExists(jsonDirPath)) {
				Files.createDirectories(jsonDirPath);
			}
		} catch (IOException e) {
			logger.error("Failed to initialize configuration directory: {}", targetConfigDir.getAbsolutePath(), e);
			throw new UncheckedIOException(
					"Failed to initialize configuration directory: " + targetConfigDir.getAbsolutePath(), e);
		}
	}

	private ConfigResetChoice resolveResetChoice() {
		if (resetChoiceSupplier != null) {
			ConfigResetChoice choice = resetChoiceSupplier.get();
			return choice != null ? choice : ConfigResetChoice.CANCEL;
		}
		return showConfigResetDialog();
	}

	/**
	 * Displays a dialog asking the user whether to keep the existing user-home configuration
	 * or reset it with the bundled configuration directory.
	 *
	 * @return the selected {@link ConfigResetChoice}, or {@link ConfigResetChoice#CANCEL} if closed.
	 */
	private ConfigResetChoice showConfigResetDialog() {
		String title = "Existing Configuration Found";
		String message = buildResetDialogMessage(softwareConfig, targetConfigDir);
		String[] options = { OPTION_KEEP_EXISTING, OPTION_RESET_CONFIG };

		int choice = JOptionPane.showOptionDialog(null,
				message,
				title,
				JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE,
				EGPSShellIcons.get("eGPS_logo16x16.png"),
				options,
				options[0]
		);

		return mapDialogChoice(choice);
	}

	static ConfigResetChoice mapDialogChoice(int optionIndex) {
		if (optionIndex == 0) {
			return ConfigResetChoice.KEEP_EXISTING;
		}
		if (optionIndex == 1) {
			return ConfigResetChoice.RESET_WITH_NEW;
		}
		return ConfigResetChoice.CANCEL;
	}

	static String buildResetDialogMessage(File softwareConfig, File targetConfigDir) {
		String targetPath = targetConfigDir.getAbsolutePath();
		String sourcePath = softwareConfig.getAbsolutePath();
		return "eGPS stores its runtime configuration in your user home directory:\n"
				+ targetPath + "\n\n"
				+ "An existing configuration directory was detected at this location.\n"
				+ "The \"config\" folder in the software directory is only an initial template for first-time setup:\n"
				+ sourcePath + "\n\n"
				+ "Please choose how to proceed:\n"
				+ "- " + OPTION_KEEP_EXISTING + ": Keep your current configuration in user home unchanged,\n"
				+ "  and remove the temporary \"config\" folder in the software directory so this prompt will not reappear.\n"
				+ "- " + OPTION_RESET_CONFIG + ": Replace your existing configuration in user home with the\n"
				+ "  default configuration from this package (existing settings and plugins will be overwritten).\n\n"
				+ "Closing this dialog cancels startup without modifying either directory.";
	}

	private static boolean isSamePath(File first, File second) {
		Path p1 = first.toPath().toAbsolutePath().normalize();
		Path p2 = second.toPath().toAbsolutePath().normalize();
		if (p1.equals(p2)) {
			return true;
		}
		try {
			if (Files.exists(p1) && Files.exists(p2)) {
				return Files.isSameFile(p1, p2);
			}
		} catch (IOException ignored) {
			// Fall back to normalized path comparison.
		}
		return false;
	}

}
