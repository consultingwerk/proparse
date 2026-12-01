package test;

import java.io.File;

/**
 * Resolves the locations the JUnit tests need, instead of absolute paths of one developer machine
 * (SCL-6417).
 *
 * <ul>
 * <li>Files of this repository are addressed relative to the repository root (the working directory
 * of a test run, see README.md), e.g. <code>src/test/SCL3260/testCode.p</code>.</li>
 * <li>The SmartComponent Library workspace (the folder holding <code>ABL</code> and <code>UnitTests</code>)
 * comes from the system property <code>scl.workspace</code> or the environment variable
 * <code>SCL_WORKSPACE</code> (or <code>SCL-WORKSPACE</code>, as set by
 * <code>Scripts/scl-workspace-config.cmd</code>).</li>
 * <li>The OpenEdge installation comes from the system property <code>dlc</code> or the environment
 * variable <code>DLC</code>.</li>
 * </ul>
 *
 * The PROPATH files (<code>src/test/propath*.txt</code>) refer to these locations with the placeholders
 * <code>${SCL_WORKSPACE}</code>, <code>${DLC}</code> and <code>${PROPARSE_HOME}</code> (the repository root).
 */
public final class TestPaths {

	private TestPaths() {
	}

	/** Returns the SmartComponent Library workspace folder, or null when it is not configured. */
	public static String sclWorkspace() {
		return firstNonEmpty(System.getProperty("scl.workspace"), System.getenv("SCL_WORKSPACE"), System.getenv("SCL-WORKSPACE"));
	}

	/** Returns the OpenEdge installation folder, or null when it is not configured. */
	public static String dlc() {
		return firstNonEmpty(System.getProperty("dlc"), System.getenv("DLC"));
	}

	/** Returns the root folder of this repository (the working directory of the test run). */
	public static String proparseHome() {
		return new File("").getAbsolutePath();
	}

	/**
	 * Returns a file of the SmartComponent Library workspace.
	 * @param relativePath The path relative to the workspace folder, e.g. "UnitTests/Consultingwerk/..."
	 * @throws IllegalStateException when the workspace is not configured
	 */
	public static File sclWorkspaceFile(String relativePath) {
		String workspace = sclWorkspace();
		if (workspace == null) {
			throw new IllegalStateException("This test needs the SmartComponent Library workspace. Set the system property "
					+ "scl.workspace or the environment variable SCL_WORKSPACE to the folder holding ABL and UnitTests.");
		}
		return new File(workspace, relativePath);
	}

	/** Returns the path of a file or folder of the SmartComponent Library workspace, see sclWorkspaceFile. */
	public static String sclWorkspacePath(String relativePath) {
		return sclWorkspaceFile(relativePath).getPath();
	}

	/**
	 * Expands the placeholders ${SCL_WORKSPACE}, ${DLC} and ${PROPARSE_HOME} in a comma delimited PROPATH.
	 * Entries whose placeholder is not configured are left out (with a warning on stderr), so tests that do
	 * not need them still run on a machine without an OpenEdge installation or SmartComponent Library workspace.
	 */
	public static String expand(String propath) {
		StringBuilder result = new StringBuilder();
		for (String entry : propath.split(",")) {
			String expanded = expandEntry(entry.trim());
			if (expanded == null || expanded.length() == 0) {
				continue;
			}
			if (result.length() > 0) {
				result.append(',');
			}
			result.append(expanded);
		}
		return result.toString();
	}

	private static String expandEntry(String entry) {
		String result = entry;
		result = replace(result, "${SCL_WORKSPACE}", sclWorkspace());
		result = replace(result, "${DLC}", dlc());
		result = replace(result, "${PROPARSE_HOME}", proparseHome());
		if (result == null) {
			System.err.println("PROPATH entry " + entry + " skipped, its location is not configured (see test.TestPaths)");
		}
		return result;
	}

	private static String replace(String value, String placeholder, String replacement) {
		if (value == null || value.indexOf(placeholder) < 0) {
			return value;
		}
		if (replacement == null) {
			return null;
		}
		return value.replace(placeholder, replacement);
	}

	private static String firstNonEmpty(String... values) {
		for (String value : values) {
			if (value != null && value.trim().length() > 0) {
				return value.trim();
			}
		}
		return null;
	}
}
