# SimpleQuery — A Simple Query Language for OpenSearch (PoC Design)

A proof-of-concept program that implements a small query language for OpenSearch,
specified with ANTLR, driven from a Read-Eval-Print loop (REPL). The initial scope
is **full-text similarity search** using OpenSearch `match` queries.

## Decisions

- **Similarity type:** Full-text `match` query. No embeddings, no vector index —
  works on any text index out of the box.
- **Implementation language / ANTLR target:** Java (canonical ANTLR pairing,
  first-class `opensearch-java` client).

## The pipeline

The program is a straight-line pipeline, one stage per concern. The REPL wraps
stages 1–5 in a loop with error recovery, so a bad query prints an error and
returns to the prompt instead of crashing.

```
input string
   → [ANTLR Lexer]      tokens
   → [ANTLR Parser]     parse tree
   → [Visitor]          AST / OpenSearch query DSL (JSON)
   → [Executor]         opensearch client → results
   → [Printer]          formatted docs
```

## Grammar sketch

Even for "just similarity," start with a small but real grammar.

```antlr
grammar SimpleQuery;

query   : SIMILAR TO text (IN field)? (LIMIT INT)? EOF ;

text    : STRING ;
field   : IDENT ;

SIMILAR : 'similar' ;
TO      : 'to' ;
IN      : 'in' ;
LIMIT   : 'limit' ;

STRING  : '"' (~["\\] | '\\' .)* '"' ;
IDENT   : [a-zA-Z_][a-zA-Z_0-9]* ;
INT     : [0-9]+ ;
WS      : [ \t\r\n]+ -> skip ;
```

Example session:

```
> similar to "climate change policy" in abstract limit 5
```

Keeping `query` as the single entry rule terminated with `EOF` forces the parser
to consume the *whole* line and reject trailing garbage — important in a REPL.

## Two things to design in from the start

Cheap now, painful later:

1. **A custom ANTLR `BaseErrorListener`.** The default prints to stderr and can
   throw. Replace it with one that collects syntax errors into a list you can
   pretty-print at the REPL. This is the difference between a usable and an
   infuriating REPL.

2. **An AST as an intermediate step**, not parse-tree → JSON directly. A tiny
   record like `SimilarityQuery(text, field, limit)` decouples the grammar from
   the OpenSearch DSL. When you add the second query type, the executor speaks
   AST, not parse trees.

## Project structure (Maven)

```
simplequery/
├── pom.xml                    # antlr4-maven-plugin + opensearch-java + jline
├── src/main/antlr4/.../SimpleQuery.g4
└── src/main/java/.../
    ├── ast/SimilarityQuery.java     # record: text, field, limit
    ├── QueryBuilder.java            # SimpleQueryBaseVisitor → AST
    ├── CollectingErrorListener.java # BaseErrorListener → List<String>
    ├── OpenSearchExecutor.java      # AST → match query → results
    └── Repl.java                    # main loop
```

The `antlr4-maven-plugin` generates the lexer/parser/visitor into
`target/generated-sources` at build time — never hand-edit or check in generated
code.

## The mapping layer (AST → OpenSearch)

With `opensearch-java`, the executor turns the `SimilarityQuery` record into a
typed request:

```java
SearchResponse<JsonData> resp = client.search(s -> s
    .index(indexName)
    .size(q.limit())                     // default e.g. 10 if absent
    .query(qq -> qq
        .match(m -> m
            .field(q.field())            // default field if absent
            .query(fq -> fq.stringValue(q.text())))),
    JsonData.class);
```

**Design note:** `match` needs a target field, but the grammar makes `IN field`
optional. Decide the default — either a configured default field (`content`), or
switch to `multi_match` across a field list when none is given. Recommended: wire
a `--field` / config default so the grammar stays clean.

## The REPL

JLine provides history, line editing, and Ctrl-D handling for free — worth the one
dependency over raw `Scanner`. The loop is deliberately dumb so all the
intelligence lives in the pipeline:

```java
while ((line = reader.readLine("query> ")) != null) {
    if (isMetaCommand(line)) { handleMeta(line); continue; }  // \index, \help, \quit
    var errors = new CollectingErrorListener();
    var tree   = parse(line, errors);
    if (errors.hasErrors()) { printErrors(errors); continue; }  // one bad line never kills the loop
    var ast    = new QueryBuilder().visit(tree);
    var docs   = executor.run(ast);
    printer.print(docs);   // table: score + a couple of source fields
}
```

Build in from the first commit:

- **Meta-commands** (`\index papers`, `\help`, `\quit`) parsed *outside* the
  grammar. Keeps REPL control-flow out of the query language — `\quit` should not
  be a grammar rule.
- **Show the `_score`** in output. For "similarity" it is the whole point, and it
  makes the `match` query's relevance visible while tuning the grammar.

## Suggested build order

1. `.g4` grammar + a throwaway `main` that prints the parse tree
   (`tree.toStringTree(parser)`) — validates the grammar in isolation, no
   OpenSearch yet.
2. Visitor → AST + the error listener. Unit-test with string inputs, no I/O.
3. Executor against a local OpenSearch (single Docker container, one index with a
   `content` field, a handful of docs).
4. Wrap in the JLine REPL + meta-commands.

Each step is independently testable, and there is something runnable after step 1.

## Where this design is built to grow

The AST boundary is the payoff. Adding the next query type later — `where year >
2020`, boolean `and`/`or`, or eventually swapping in k-NN vector search — means:
add grammar rules, add AST node types, add executor cases. The REPL and error
handling never change. You extend a pipeline, you do not rewrite one.
