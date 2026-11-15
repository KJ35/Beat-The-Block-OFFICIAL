

package main;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.platform.engine.DiscoverySelector;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) throws IOException {
        List<DiscoverySelector> testSelectors = findTestSelectors();
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(testSelectors.toArray(new DiscoverySelector[0]))
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        Launcher launcher = LauncherFactory.create();
        launcher.execute(request, listener);

        TestExecutionSummary summary = listener.getSummary();
        PrintWriter output = new PrintWriter(System.out, true);
        PrintWriter errors = new PrintWriter(System.err, true);
        summary.printTo(output);
        summary.printFailuresTo(errors);

        if (summary.getTestsFoundCount() == 0) {
            throw new IllegalStateException("JUnit did not discover any tests.");
        }
        if (summary.getTotalFailureCount() > 0) {
            throw new IllegalStateException("JUnit tests failed.");
        }
    }

    private static List<DiscoverySelector> findTestSelectors() throws IOException {
        List<DiscoverySelector> selectors = new ArrayList<>();
        Pattern packagePattern = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");

        for (Path testClassesRoot : findTestClasspathRoots()) {
            Path projectRoot = testClassesRoot.getParent().getParent();
            Path testSourceRoot = projectRoot.resolve("testing").resolve("src");
            if (!Files.isDirectory(testSourceRoot)) {
                continue;
            }

            try (Stream<Path> paths = Files.walk(testSourceRoot)) {
                Iterator<Path> sources = paths
                        .filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".java"))
                        .iterator();
                while (sources.hasNext()) {
                    Path source = sources.next();
                    String sourceText = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
                    Matcher packageDeclaration = packagePattern.matcher(sourceText);
                    String className = source.getFileName().toString();
                    className = className.substring(0, className.length() - ".java".length());
                    if (packageDeclaration.find()) {
                        className = packageDeclaration.group(1) + "." + className;
                    }
                    selectors.add(DiscoverySelectors.selectClass(className));
                }
            }
        }

        if (selectors.isEmpty()) {
            throw new IllegalStateException("No Java test source files were found in the testing folder.");
        }
        return selectors;
    }

    private static Set<Path> findTestClasspathRoots() {
        Set<Path> roots = new HashSet<>();
        String classpath = System.getProperty("java.class.path", "");
        for (String entry : classpath.split(Pattern.quote(File.pathSeparator))) {
            if (entry.isEmpty()) {
                continue;
            }

            Path path = Paths.get(entry).toAbsolutePath().normalize();
            Path fileName = path.getFileName();
            if (Files.isDirectory(path) && fileName != null && "test-classes".equals(fileName.toString())) {
                roots.add(path);
            }
        }

        if (roots.isEmpty()) {
            throw new IllegalStateException("No compiled test-classes directory was found on the classpath.");
        }
        return roots;
    }
}

