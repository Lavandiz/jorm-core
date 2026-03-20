package com.Jorm.Dal.Mysql;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class EntityMeta {
    private final Class<? extends IEntity> entityType;
    private final String tableName;
    private final List<FieldMeta> fields;
    private final FieldMeta primaryKey;

    private EntityMeta(Class<? extends IEntity> entityType, String tableName, List<FieldMeta> fields, FieldMeta primaryKey) {
        this.entityType = entityType;
        this.tableName = tableName;
        this.fields = Collections.unmodifiableList(fields);
        this.primaryKey = primaryKey;
    }

    static EntityMeta from(IEntity entity) {
        @SuppressWarnings("unchecked")
        Class<? extends IEntity> type = (Class<? extends IEntity>) entity.getClass();
        return from(type);
    }

    static EntityMeta from(Class<? extends IEntity> entityType) {
        List<FieldMeta> metas = new ArrayList<FieldMeta>();
        FieldMeta primaryKey = null;

        for (Field field : entityType.getDeclaredFields()) {
            String name = field.getName();
            if (!(name.endsWith("_pm") || name.endsWith("_cn"))) {
                continue;
            }

            Class<?> fieldType = field.getType();
            if (IEntity.class.isAssignableFrom(fieldType)) {
                metas.add(new FieldMeta(field, name, fieldType, FieldMeta.Kind.RELATION, fieldType.getSimpleName().toLowerCase()));
                continue;
            }

            FieldMeta.Kind kind = name.endsWith("_pm") ? FieldMeta.Kind.PRIMARY_KEY : FieldMeta.Kind.COLUMN;
            FieldMeta meta = new FieldMeta(field, name, fieldType, kind, null);
            metas.add(meta);
            if (kind == FieldMeta.Kind.PRIMARY_KEY) {
                primaryKey = meta;
            }
        }

        if (primaryKey == null) {
            throw new IllegalStateException("Entity " + entityType.getName() + " must contain one *_pm field.");
        }

        return new EntityMeta(entityType, entityType.getSimpleName().toLowerCase(), metas, primaryKey);
    }

    Class<? extends IEntity> getEntityType() {
        return entityType;
    }

    String getTableName() {
        return tableName;
    }

    List<FieldMeta> getFields() {
        return fields;
    }

    List<FieldMeta> getColumnFields() {
        List<FieldMeta> columns = new ArrayList<FieldMeta>();
        for (FieldMeta field : fields) {
            if (field.isColumn()) {
                columns.add(field);
            }
        }
        return columns;
    }

    List<FieldMeta> getPersistableFields() {
        List<FieldMeta> columns = new ArrayList<FieldMeta>();
        for (FieldMeta field : fields) {
            if (field.isPrimaryKey() || field.isColumn()) {
                columns.add(field);
            }
        }
        return columns;
    }

    List<FieldMeta> getRelationFields() {
        List<FieldMeta> relations = new ArrayList<FieldMeta>();
        for (FieldMeta field : fields) {
            if (field.isRelation()) {
                relations.add(field);
            }
        }
        return relations;
    }

    FieldMeta getPrimaryKey() {
        return primaryKey;
    }
}
