package com.Jorm.Dal.Mysql;

public class SqlExpressionWhere {
    private final SqlExpression expression;
    private final IEntity entity;
    private final String fieldName;
    private final boolean chained;

    SqlExpressionWhere(SqlExpression expression, IEntity entity, String fieldName, boolean chained) {
        this.expression = expression;
        this.entity = entity;
        this.fieldName = fieldName;
        this.chained = chained;
    }

    public SqlCondition Equal(Object value) {
        return apply(WhereOperator.EQUAL, value);
    }

    public SqlCondition NotEqual(Object value) {
        return apply(WhereOperator.NOT_EQUAL, value);
    }

    public SqlCondition GreaterThan(Object value) {
        return apply(WhereOperator.GREATER_THAN, value);
    }

    public SqlCondition LessThan(Object value) {
        return apply(WhereOperator.LESS_THAN, value);
    }

    public SqlCondition GreaterThanOrEqualTo(Object value) {
        return apply(WhereOperator.GREATER_THAN_OR_EQUAL, value);
    }

    public SqlCondition LessThanOrEqualTo(Object value) {
        return apply(WhereOperator.LESS_THAN_OR_EQUAL, value);
    }

    public SqlCondition LIKE(Object value) {
        return apply(WhereOperator.LIKE, value);
    }

    private SqlCondition apply(WhereOperator operator, Object value) {
        if (!chained) {
            expression.getSql().append(" WHERE ");
        }
        expression.getSql().append('(').append(fieldName).append(' ').append(operator.getSql()).append(" ?)");
        expression.getParams().add(value);
        expression.getParamTypes().add(value == null ? String.class : value.getClass());
        return new SqlCondition(expression, entity);
    }
}
