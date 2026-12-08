import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Run from the repository root with: java tools/Build.java <command> */
class Build {
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length == 0 || "--help".equals(args[0])) {
            System.out.println("Usage: java tools/Build.java <run [--empty] | test | benchmark | build>");
            return;
        }

        String command = args[0];
        if (!List.of("run", "test", "benchmark", "build").contains(command)
            || (!"run".equals(command) && args.length > 1)) {
            System.err.println("Unknown build command or unexpected arguments. Use --help.");
            System.exit(2);
        }
        if (!Files.isDirectory(Path.of("src/main/java"))) {
            System.err.println("Run this command from the repository root.");
            System.exit(2);
        }

        Path classes = Files.createTempDirectory("hospital-classes-");
        int result;
        try {
            result = compileAndExecute(classes, command, Arrays.copyOfRange(args, 1, args.length));
        } finally {
            try (Stream<Path> files = Files.walk(classes)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).collect(Collectors.toList())) {
                    Files.delete(file);
                }
            }
        }
        if (result != 0) {
            System.exit(result);
        }
    }

    private static int compileAndExecute(Path classes, String command, String[] appArgs)
        throws IOException, InterruptedException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            System.err.println("A full JDK (11 or later) is required.");
            return 2;
        }
        List<String> options = new ArrayList<>(
            List.of("--release", "11", "-encoding", "UTF-8", "-Xlint:all", "-Werror", "-d", classes.toString()));
        addSources(options, Path.of("src/main/java"));
        if ("test".equals(command)) {
            addSources(options, Path.of("src/test/java"));
        } else if ("benchmark".equals(command)) {
            addSources(options, Path.of("src/benchmark/java"));
        }
        int compilation = compiler.run(null, System.out, System.err, options.toArray(new String[0]));
        if (compilation != 0) {
            return compilation;
        }

        switch (command) {
            case "run":
                return launch(classes, "hospital.Main", appArgs);
            case "test":
                return launch(classes, "hospital.AllTests");
            case "benchmark":
                return launch(classes, "hospital.benchmark.Benchmark");
            case "build":
                return packageJar(classes);
            default:
                throw new AssertionError(command);
        }
    }

    private static void addSources(List<String> options, Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(path -> path.toString().endsWith(".java"))
                .map(Path::toString)
                .sorted()
                .forEach(options::add);
        }
    }

    private static int launch(Path classes, String mainClass, String... args)
        throws IOException, InterruptedException {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        if (!Files.isRegularFile(java)) {
            java = java.resolveSibling("java.exe");
        }
        List<String> command = new ArrayList<>(
            List.of(java.toString(), "-cp", classes.toString(), mainClass));
        command.addAll(List.of(args));
        return new ProcessBuilder(command).inheritIO().start().waitFor();
    }

    private static int packageJar(Path classes) throws IOException {
        Path jar = Files.createDirectories(Path.of("build")).resolve("hospital-workflow-simulator.jar");
        java.util.spi.ToolProvider jarTool = java.util.spi.ToolProvider.findFirst("jar").orElseThrow();
        int result = jarTool.run(System.out, System.err, "--create", "--file", jar.toString(),
            "--main-class", "hospital.Main", "-C", classes.toString(), ".");
        if (result == 0) {
            System.out.println("Created " + jar);
        }
        return result;
    }
}
