package com.Jorm.Dal.Mysql;

import java.lang.reflect.Field;

final class FieldMeta {
    enum Kind {
        PRIMARY_KEY,
        COLUMN,
        RELATION
    }

    private final Field field;
    private final String fieldName;
    private final Class<?> fieldType;
    private final Kind kind;
    private final String relationTargetTable;

    FieldMeta(Field field, String fieldName, Class<?> fieldType, Kind kind, String relationTargetTable) {
        this.field = field;
        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.kind = kind;
        this.relationTargetTable = relationTargetTable;
        this.field.setAccessible(true);
    }

    Field getField() {
        return field;
    }

    String getFieldName() {
        return fieldName;
    }

    Class<?> getFieldType() {
        return fieldType;
    }

    Kind getKind() {
        return kind;
    }

    boolean isPrimaryKey() {
        return kind == Kind.PRIMARY_KEY;
    }

    boolean isColumn() {
        return kind == Kind.COLUMN;
    }

    boolean isRelation() {
        return kind == Kind.RELATION;
    }

    String getRelationTargetTable() {
        return relationTargetTable;
    }
}
