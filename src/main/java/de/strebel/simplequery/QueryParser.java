package de.strebel.simplequery;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 * One place that wires the lexer + parser + error listener together, so tests and the
 * (future) REPL all parse the same way.
 */
public final class QueryParser {

    private QueryParser() {
    }

    /**
     * Parses a single query line. The default (console) error listeners are removed
     * from both the lexer and parser and replaced with the supplied collecting
     * listener, so syntax errors are gathered rather than printed/thrown.
     *
     * @param line     the input line
     * @param listener collector that will receive any lexer/parser syntax errors
     * @return the parse tree; check {@code listener.hasErrors()} before using it
     */
    public static SimpleQueryParser.QueryContext parse(String line, CollectingErrorListener listener) {
        SimpleQueryLexer lexer = new SimpleQueryLexer(CharStreams.fromString(line));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);

        SimpleQueryParser parser = new SimpleQueryParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(listener);

        return parser.query();
    }
}
