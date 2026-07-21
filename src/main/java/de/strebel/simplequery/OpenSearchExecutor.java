package de.strebel.simplequery;

import de.strebel.simplequery.ast.SimilarityQuery;

/**
 * STUB (build step 3). Turns a {@link SimilarityQuery} AST into an OpenSearch
 * {@code match} query and runs it against a live cluster.
 *
 * <p>Deliberately not wired yet: the current skeleton stops at the AST stage and has
 * no OpenSearch/network dependency at runtime. When implemented, this class holds the
 * mapping layer and applies defaults for absent {@code field}/{@code limit}.
 *
 * <pre>{@code
 * // TODO build step 3 -- with opensearch-java:
 * SearchResponse<JsonData> resp = client.search(s -> s
 *     .index(indexName)
 *     .size(q.limit().orElse(10))
 *     .query(qq -> qq
 *         .match(m -> m
 *             .field(q.field().orElse(defaultField))
 *             .query(fq -> fq.stringValue(q.text())))),
 *     JsonData.class);
 * }</pre>
 */
public class OpenSearchExecutor {

    private final String indexName;
    private final String defaultField;

    public OpenSearchExecutor(String indexName, String defaultField) {
        this.indexName = indexName;
        this.defaultField = defaultField;
    }

    public String indexName() {
        return indexName;
    }

    public String defaultField() {
        return defaultField;
    }

    /**
     * @throws UnsupportedOperationException always -- not implemented until build step 3.
     */
    public Object run(SimilarityQuery query) {
        throw new UnsupportedOperationException(
                "OpenSearchExecutor is a stub; wiring the opensearch-java client is build step 3");
    }
}
