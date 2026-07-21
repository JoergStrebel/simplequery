package de.strebel.simplequery;

import de.strebel.simplequery.ast.SimilarityQuery;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class QueryBuilderTest {

    private static SimilarityQuery build(String input) {
        var errors = new CollectingErrorListener();
        var tree = QueryParser.parse(input, errors);
        assertFalse(errors.hasErrors(), () -> "unexpected syntax errors: " + errors.errors());
        return new QueryBuilder().visit(tree);
    }

    @Test
    void fullQueryWithFieldAndLimit() {
        SimilarityQuery ast = build("similar to \"climate change policy\" in abstract limit 5");
        assertEquals("climate change policy", ast.text());
        assertEquals(Optional.of("abstract"), ast.field());
        assertEquals(OptionalInt.of(5), ast.limit());
    }

    @Test
    void textOnly() {
        SimilarityQuery ast = build("similar to \"hello world\"");
        assertEquals("hello world", ast.text());
        assertEquals(Optional.empty(), ast.field());
        assertEquals(OptionalInt.empty(), ast.limit());
    }

    @Test
    void fieldWithoutLimit() {
        SimilarityQuery ast = build("similar to \"neural nets\" in content");
        assertEquals("neural nets", ast.text());
        assertEquals(Optional.of("content"), ast.field());
        assertEquals(OptionalInt.empty(), ast.limit());
    }

    @Test
    void limitWithoutField() {
        SimilarityQuery ast = build("similar to \"neural nets\" limit 3");
        assertEquals("neural nets", ast.text());
        assertEquals(Optional.empty(), ast.field());
        assertEquals(OptionalInt.of(3), ast.limit());
    }

    @Test
    void unescapesQuotesAndBackslashes() {
        SimilarityQuery ast = build("similar to \"say \\\"hi\\\" \\\\ now\"");
        assertEquals("say \"hi\" \\ now", ast.text());
    }
}
