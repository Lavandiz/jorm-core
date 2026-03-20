package com.Jorm.Dal.Mysql;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class JormQueryDal {
    private final IQuery projectionTemplate;
    private final IEntity[] entities;
    private final MysqlDatabaseEngine dbEngine;
    private final String baseSql;
    private final List<Object> params;
    private final List<Class<?>> paramTypes;

    public JormQueryDal(IQuery projectionTemplate, IEntity... entities) {
        if (entities == null || entities.length == 0) {
            throw new IllegalArgumentException("At least one entity is required for query projection.");
        }
        this.projectionTemplate = projectionTemplate;
        this.entities = entities;
        this.dbEngine = new MysqlDatabaseEngine();
        this.params = new ArrayList<Object>();
        this.paramTypes = new ArrayList<Class<?>>();
        this.baseSql = buildBaseSql();
    }

    public <T extends IQuery> List<T> SelectAll() {
        @SuppressWarnings("unchecked")
        Class<T> projectionType = (Class<T>) projectionTemplate.getClass();
        return dbEngine.executeProjectionQuery(baseSql, params, paramTypes, projectionType, entities);
    }

    public JormQueryWhere addStatement(IEntity entity, String fieldName) {
        validateQualifiedField(entity, fieldName);
        return new JormQueryWhere(this, tableName(entity) + "." + fieldName);
    }

    String getBaseSql() {
        return baseSql;
    }

    List<Object> getParams() {
        return params;
    }

    List<Class<?>> getParamTypes() {
        return paramTypes;
    }

    IEntity[] getEntities() {
        return entities;
    }

    IQuery getProjectionTemplate() {
        return projectionTemplate;
    }

    private String buildBaseSql() {
        StringBuilder select = new StringBuilder("SELECT ");
        StringBuilder from = new StringBuilder(" FROM ");
        StringBuilder where = new StringBuilder();

        List<String> tableNames = new ArrayList<String>();
        for (IEntity entity : entities) {
            EntityMeta meta = EntityMeta.from(entity);
            tableNames.add(meta.getTableName());
            for (FieldMeta field : meta.getPersistableFields()) {
                select.append(meta.getTableName())
                        .append('.')
                        .append(field.getFieldName())
                        .append(" AS ")
                        .append(meta.getTableName())
                        .append('_')
                        .append(field.getFieldName())
                        .append(',');
            }
            from.append(meta.getTableName()).append(" AS ").append(meta.getTableName()).append(',');
        }
        select.setLength(select.length() - 1);
        from.setLength(from.length() - 1);

        boolean firstJoin = true;
        for (IEntity entity : entities) {
            EntityMeta meta = EntityMeta.from(entity);
            for (FieldMeta relation : meta.getRelationFields()) {
                if (tableNames.contains(relation.getRelationTargetTable())) {
                    FieldMeta primaryKey = findPrimaryKeyByTable(relation.getRelationTargetTable());
                    if (!firstJoin) {
                        where.append(" AND ");
                    }
                    where.append(meta.getTableName())
                            .append('.')
                            .append(primaryKey.getFieldName())
                            .append(" = ")
                            .append(relation.getRelationTargetTable())
                            .append('.')
                            .append(relation.getFieldName());
                    firstJoin = false;
                }
            }
        }

        if (where.length() == 0) {
            return select.append(from).toString();
        }
        return select.append(from).append(" WHERE ").append(where).toString();
    }

    private FieldMeta findPrimaryKeyByTable(String tableName) {
        for (IEntity entity : entities) {
            EntityMeta meta = EntityMeta.from(entity);
            if (meta.getTableName().equals(tableName)) {
                return meta.getPrimaryKey();
            }
        }
        throw new IllegalStateException("No related entity found for table: " + tableName);
    }

    private void validateQualifiedField(IEntity entity, String fieldName) {
        if (fieldName == null || !fieldName.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Unsafe SQL field name: " + fieldName);
        }
        EntityMeta meta = EntityMeta.from(entity);
        for (FieldMeta field : meta.getPersistableFields()) {
            if (field.getFieldName().equals(fieldName)) {
                return;
            }
        }
        throw new IllegalArgumentException("Field not found in entity: " + fieldName);
    }

    private String tableName(IEntity entity) {
        return entity.getClass().getSimpleName().toLowerCase();
    }
}
