grammar SimpleQuery;

// Single entry rule terminated with EOF forces the parser to consume the whole
// line and reject trailing garbage -- important in a REPL.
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
