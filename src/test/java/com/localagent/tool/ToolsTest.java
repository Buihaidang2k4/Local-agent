package com.localagent.tool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ToolsTest {

    @Test
    void calculates() {
        CalculatorTools tools = new CalculatorTools();
        assertEquals("7006652", tools.calculateExpression("1234 * 5678"));
        assertEquals("12400", tools.calculateExpression("(1200 + 350) * 8"));
        assertTrue(tools.calculateExpression("1/0").startsWith("Cannot calculate"));
        assertTrue(tools.calculateExpression("System.exit(1)").startsWith("Cannot calculate"));
    }

    @Test
    void readsOnlyNonSecretFilesInsideRoot(@TempDir Path temp) throws IOException {
        Path root = Files.createDirectory(temp.resolve("project"));
        Files.writeString(root.resolve("App.java"), "class App { String token; }");
        Files.writeString(root.resolve(".env"), "token=secret");
        Files.writeString(temp.resolve("outside.txt"), "token outside");
        CodeTools tools = new CodeTools(root.toString());

        assertEquals("App.java:1: class App { String token; }", tools.searchCode("TOKEN"));
        assertTrue(tools.readCode("App.java", 1).startsWith("1: class App"));
        assertFalse(tools.readCode(".env", 1).contains("secret"));
        assertFalse(tools.readCode("../outside.txt", 1).contains("outside"));
        assertFalse(tools.readCode(temp.resolve("outside.txt").toString(), 1).contains("token"));
    }

    @Test
    void codeAccessIsOffByDefault() {
        assertFalse(new CodeTools("").isCodeAccessEnabled());
    }
}
