package de.strebel.simplequery;

import de.strebel.simplequery.ast.SimilarityQuery;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * Turns a validated {@link SimpleQueryParser.QueryContext} parse tree into a
 * {@link SimilarityQuery} AST node.
 *
 * <p>Visitor rather than a direct parse-tree -&gt; JSON step: the AST is the stable
 * boundary the executor depends on.
 */
public class QueryBuilder extends SimpleQueryBaseVisitor<SimilarityQuery> {

    @Override
    public SimilarityQuery visitQuery(SimpleQueryParser.QueryContext ctx) {
        String text = unquote(ctx.text().STRING().getText());

        Optional<String> field = ctx.field() == null
                ? Optional.empty()
                : Optional.of(ctx.field().IDENT().getText());

        OptionalInt limit = ctx.INT() == null
                ? OptionalInt.empty()
                : OptionalInt.of(Integer.parseInt(ctx.INT().getText()));

        return new SimilarityQuery(text, field, limit);
    }

    /**
     * Strips the surrounding double quotes from a STRING token and resolves the
     * escape sequences the grammar allows ({@code \"}, {@code \\}, and {@code \x}
     * for any other char {@code x}).
     */
    private static String unquote(String raw) {
        // raw includes the opening and closing quotes.
        String body = raw.substring(1, raw.length() - 1);
        StringBuilder sb = new StringBuilder(body.length());
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '\\' && i + 1 < body.length()) {
                sb.append(body.charAt(++i));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
