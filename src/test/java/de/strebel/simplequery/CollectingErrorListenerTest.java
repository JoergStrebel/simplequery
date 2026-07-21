package de.strebel.simplequery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectingErrorListenerTest {

    private static CollectingErrorListener parse(String input) {
        var errors = new CollectingErrorListener();
        QueryParser.parse(input, errors);
        return errors;
    }

    @Test
    void validQueryHasNoErrors() {
        assertFalse(parse("similar to \"climate change policy\" in abstract limit 5").hasErrors());
    }

    @Test
    void missingToKeyword() {
        assertTrue(parse("similar \"x\"").hasErrors());
    }

    @Test
    void trailingGarbageIsRejected() {
        // EOF in the entry rule forces the whole line to be consumed.
        assertTrue(parse("similar to \"x\" limit 5 extra").hasErrors());
    }

    @Test
    void unterminatedString() {
        CollectingErrorListener errors = parse("similar to \"unterminated");
        assertTrue(errors.hasErrors());
    }

    @Test
    void collectsMessageDetails() {
        CollectingErrorListener errors = parse("similar to");
        assertTrue(errors.hasErrors());
        assertFalse(errors.errors().isEmpty());
        assertFalse(errors.errors().get(0).message().isBlank());
    }
}
