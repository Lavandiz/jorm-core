package com.Jorm.Dal.Mysql;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MysqlDatabaseEngine {
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(JormConfig.getJdbcUrl(), JormConfig.getUsername(), JormConfig.getPassword());
    }

    public int executeUpdate(String sql, List<Object> params, List<Class<?>> paramTypes) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = openConnection();
            ps = conn.prepareStatement(sql);
            bindAll(ps, params, paramTypes);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("SQL update failed: " + e.getMessage() + " | SQL=" + sql, e);
        } finally {
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    public long executeInsert(String sql, List<Object> params, List<Class<?>> paramTypes) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = openConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bindAll(ps, params, paramTypes);
            ps.executeUpdate();
            keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getLong(1);
            }
            return -1L;
        } catch (SQLException e) {
            throw new RuntimeException("SQL insert failed: " + e.getMessage() + " | SQL=" + sql, e);
        } finally {
            closeQuietly(keys);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    public long executeCount(String sql, List<Object> params, List<Class<?>> paramTypes) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = openConnection();
            ps = conn.prepareStatement(sql);
            bindAll(ps, params, paramTypes);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0L;
        } catch (SQLException e) {
            throw new RuntimeException("SQL count failed: " + e.getMessage() + " | SQL=" + sql, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    public <T extends IEntity> List<T> executeEntityQuery(String sql, List<Object> params, List<Class<?>> paramTypes,
            Class<T> entityType) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<T> results = new ArrayList<T>();
        EntityMeta meta = EntityMeta.from(entityType);
        try {
            conn = openConnection();
            ps = conn.prepareStatement(sql);
            bindAll(ps, params, paramTypes);
            rs = ps.executeQuery();
            while (rs.next()) {
                T instance = entityType.getDeclaredConstructor().newInstance();
                for (FieldMeta fieldMeta : meta.getPersistableFields()) {
                    JdbcUtils.setFieldValue(instance, fieldMeta.getField(), rs, fieldMeta.getFieldName());
                }
                results.add(instance);
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException("SQL entity query failed: " + e.getMessage() + " | SQL=" + sql, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    public <T extends IQuery> List<T> executeProjectionQuery(String sql, List<Object> params, List<Class<?>> paramTypes,
            Class<T> projectionType, IEntity[] entities) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<T> results = new ArrayList<T>();
        try {
            conn = openConnection();
            ps = conn.prepareStatement(sql);
            bindAll(ps, params, paramTypes);
            rs = ps.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            while (rs.next()) {
                T projection = projectionType.getDeclaredConstructor().newInstance();
                for (IEntity entityTemplate : entities) {
                    IEntity entity = entityTemplate.getClass().getDeclaredConstructor().newInstance();
                    EntityMeta entityMeta = EntityMeta.from(entity);
                    for (FieldMeta fieldMeta : entityMeta.getPersistableFields()) {
                        String alias = entityMeta.getTableName() + "_" + fieldMeta.getFieldName();
                        if (hasColumn(metaData, alias)) {
                            JdbcUtils.setFieldValue(entity, fieldMeta.getField(), rs, alias);
                        }
                    }
                    injectProjectionEntity(projection, entity);
                }
                results.add(projection);
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException("SQL projection query failed: " + e.getMessage() + " | SQL=" + sql, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    private void injectProjectionEntity(IQuery projection, IEntity entity) throws IllegalAccessException {
        for (Field field : projection.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getType().equals(entity.getClass())) {
                field.set(projection, entity);
                return;
            }
        }
    }

    private boolean hasColumn(ResultSetMetaData rsmd, String alias) throws SQLException {
        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            if (alias.equalsIgnoreCase(rsmd.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }

    private void bindAll(PreparedStatement ps, List<Object> params, List<Class<?>> paramTypes) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            JdbcUtils.bind(ps, i + 1, params.get(i), paramTypes.get(i));
        }
    }

    private void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
        }
    }
}
