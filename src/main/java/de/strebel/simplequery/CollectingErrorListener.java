package de.strebel.simplequery;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Replaces ANTLR's default {@code ConsoleErrorListener} (which prints to stderr and
 * can throw) with one that collects syntax errors into a list. The REPL can then
 * pretty-print them and return to the prompt instead of crashing.
 */
public class CollectingErrorListener extends BaseErrorListener {

    /** A single collected syntax error. */
    public record SyntaxError(int line, int charPositionInLine, String message) {
        @Override
        public String toString() {
            return "line " + line + ":" + charPositionInLine + " " + message;
        }
    }

    private final List<SyntaxError> errors = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {
        errors.add(new SyntaxError(line, charPositionInLine, msg));
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<SyntaxError> errors() {
        return Collections.unmodifiableList(errors);
    }
}
