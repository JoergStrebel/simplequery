package de.strebel.simplequery;

import de.strebel.simplequery.ast.SimilarityQuery;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Build step 1 deliverable: a throwaway {@code main} that reads a query, parses it,
 * and prints either the collected syntax errors or the resulting AST. Proves the
 * grammar + visitor + error listener in isolation, with no OpenSearch and no JLine.
 *
 * <p>Usage:
 * <pre>
 *   mvn -q compile exec:java -Dexec.args='similar to "climate change policy" in abstract limit 5'
 *   echo 'similar to "climate change policy"' | mvn -q compile exec:java
 * </pre>
 *
 * <p>// TODO build step 4: replace this with the JLine REPL loop + meta-commands
 * ({@code \index}, {@code \help}, {@code \quit}) and a {@code _score} result printer.
 */
public final class Repl {

    private Repl() {
    }

    public static void main(String[] args) throws IOException {
        String line = args.length > 0 ? String.join(" ", args) : readLine();
        if (line == null || line.isBlank()) {
            System.err.println("no query provided");
            return;
        }

        var errors = new CollectingErrorListener();
        var tree = QueryParser.parse(line, errors);

        if (errors.hasErrors()) {
            System.out.println("Syntax errors:");
            errors.errors().forEach(e -> System.out.println("  " + e));
            return;
        }

        SimilarityQuery ast = new QueryBuilder().visit(tree);
        System.out.println("AST:  " + ast);
        System.out.println("Tree: " + tree.toStringTree());
    }

    private static String readLine() throws IOException {
        var reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        return reader.readLine();
    }
}
