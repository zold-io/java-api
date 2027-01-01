/*
 * SPDX-FileCopyrightText: Copyright (c) 2018-2026 Zerocracy
 * SPDX-License-Identifier: MIT
 */
package io.zold.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.tools.ToolProvider;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Compilation of the wallet lookup example in the README.
 *
 * @since 1.0
 */
final class ReadmeTest {

    @Test
    void compilesWalletLookup(@TempDir final Path folder) throws IOException {
        final Matcher snippet = Pattern.compile("(?s)```java\\R(.*?)```").matcher(
            new String(Files.readAllBytes(Paths.get("README.md")), StandardCharsets.UTF_8)
        );
        if (!snippet.find()) {
            throw new IOException("Cannot find the wallet lookup example in the README");
        }
        final Path source = folder.resolve("Lookup.java");
        Files.write(
            source,
            String.join(
                System.lineSeparator(),
                "import io.zold.api.Wallet;",
                "import io.zold.api.Wallets;",
                "import io.zold.api.WalletsIn;",
                "import java.nio.file.Paths;",
                "import org.cactoos.func.IoCheckedFunc;",
                "import org.cactoos.iterable.Filtered;",
                "final class Lookup {",
                "    Wallet find() throws java.io.IOException {",
                snippet.group(1),
                "        return wallet;",
                "    }",
                "}"
            ).getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "The README wallet lookup does not compile",
            ToolProvider.getSystemJavaCompiler().run(
                null, null, null, "-classpath", System.getProperty("surefire.test.class.path"),
                source.toString()
            ),
            Matchers.is(0)
        );
    }
}
