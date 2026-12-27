package com.localagent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Cho model đọc mã nguồn trong một thư mục, chỉ đọc. Tệp ẩn và tệp chứa khóa bí mật bị chặn. */
@Component
public class CodeTools {

    private static final Set<String> SKIP_DIRECTORIES = Set.of("target", "build", "node_modules", "dist", "out");
    private static final Set<String> SECRET_SUFFIXES = Set.of(".pem", ".key", ".p12", ".pfx", ".jks", ".keystore");
    private static final long MAX_FILE_BYTES = 500_000;
    private static final int MAX_MATCHES = 30;
    private static final int LINES_PER_READ = 120;
    private static final int MAX_LINE = 200;

    private final Path root;

    public CodeTools(@Value("${agent.tools.code-root:}") String codeRoot) {
        try {
            this.root = codeRoot.isBlank() ? null : Path.of(codeRoot.strip()).toRealPath();
        } catch (IOException e) {
            throw new UncheckedIOException("agent.tools.code-root không tồn tại: " + codeRoot, e);
        }
    }

    public boolean isCodeAccessEnabled() {
        return root != null;
    }

    @Tool(description = "Search the project's source files for a text. Returns file:line matches.")
    public String searchCode(@ToolParam(description = "Text to find, not case sensitive") String text) {
        String needle = text.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) {
                    String name = directory.equals(root) ? "" : directory.getFileName().toString();
                    return name.startsWith(".") || SKIP_DIRECTORIES.contains(name)
                            ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                    if (attributes.isRegularFile() && attributes.size() <= MAX_FILE_BYTES && isReadableFile(file)) {
                        List<String> lines = readFileLines(file);
                        for (int i = 0; i < lines.size() && matches.size() < MAX_MATCHES; i++) {
                            if (lines.get(i).toLowerCase(Locale.ROOT).contains(needle)) {
                                matches.add(root.relativize(file).toString().replace('\\', '/')
                                        + ":" + (i + 1) + ": " + shortenLine(lines.get(i).strip()));
                            }
                        }
                    }
                    return matches.size() < MAX_MATCHES ? FileVisitResult.CONTINUE : FileVisitResult.TERMINATE;
                }
            });
        } catch (IOException e) {
            return "Cannot search the project.";
        }
        return matches.isEmpty() ? "No matches." : String.join("\n", matches);
    }

    @Tool(description = "Read part of a source file of the project.")
    public String readCode(@ToolParam(description = "Path relative to the project root") String path,
                           @ToolParam(description = "First line to read, starting at 1") int fromLine) {
        try {
            // toRealPath giải cả ".." và liên kết, nên so với root mới chắc chắn
            Path file = root.resolve(path).toRealPath();
            if (!file.startsWith(root) || !Files.isRegularFile(file) || !isReadableFile(file)
                    || Files.size(file) > MAX_FILE_BYTES) {
                return "This file cannot be read.";
            }
            List<String> lines = readFileLines(file);
            int start = Math.max(fromLine, 1) - 1;
            StringBuilder result = new StringBuilder();
            for (int i = start; i < Math.min(start + LINES_PER_READ, lines.size()); i++) {
                result.append(i + 1).append(": ").append(shortenLine(lines.get(i))).append('\n');
            }
            return result.isEmpty() ? "The file has only " + lines.size() + " lines." : result.toString();
        } catch (IOException | java.nio.file.InvalidPathException e) {
            return "File not found.";
        }
    }

    private boolean isReadableFile(Path file) {
        for (Path part : root.relativize(file)) {
            String name = part.toString().toLowerCase(Locale.ROOT);
            if (name.startsWith(".") || SECRET_SUFFIXES.stream().anyMatch(name::endsWith)) {
                return false;
            }
        }
        return true;
    }

    /** Tệp không phải chữ UTF-8 được coi như rỗng. */
    private List<String> readFileLines(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of();
        }
    }

    private String shortenLine(String line) {
        return line.length() <= MAX_LINE ? line : line.substring(0, MAX_LINE) + "...";
    }
}
