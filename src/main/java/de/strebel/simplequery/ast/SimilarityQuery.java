package de.strebel.simplequery.ast;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * AST node for a full-text similarity query.
 *
 * <p>This is the intermediate representation between the ANTLR parse tree and the
 * OpenSearch query DSL. Keeping it as a small record decouples the grammar from the
 * executor: when a second query type is added, the executor speaks AST, not parse trees.
 *
 * <p>{@code field} and {@code limit} are optional to preserve whether the user actually
 * supplied them. The executor applies defaults (e.g. field {@code "content"}, size 10)
 * when they are absent, keeping the grammar clean.
 *
 * @param text  the free-text query (already unquoted/unescaped); never {@code null}
 * @param field target field, if the user wrote {@code in <field>}
 * @param limit result count, if the user wrote {@code limit <n>}
 */
public record SimilarityQuery(String text, Optional<String> field, OptionalInt limit) {

    public SimilarityQuery {
        if (text == null) {
            throw new NullPointerException("text must not be null");
        }
        if (field == null) {
            throw new NullPointerException("field must not be null (use Optional.empty())");
        }
        if (limit == null) {
            throw new NullPointerException("limit must not be null (use OptionalInt.empty())");
        }
    }

    /** Convenience factory: text only, no field, no limit. */
    public static SimilarityQuery of(String text) {
        return new SimilarityQuery(text, Optional.empty(), OptionalInt.empty());
    }
}
