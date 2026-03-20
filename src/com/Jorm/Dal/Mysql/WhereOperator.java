package com.Jorm.Dal.Mysql;

enum WhereOperator {
    EQUAL("="),
    NOT_EQUAL("<>"),
    GREATER_THAN(">"),
    LESS_THAN("<"),
    GREATER_THAN_OR_EQUAL(">="),
    LESS_THAN_OR_EQUAL("<="),
    LIKE("LIKE");

    private final String sql;

    WhereOperator(String sql) {
        this.sql = sql;
    }

    String getSql() {
        return sql;
    }
}
