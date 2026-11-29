package org.example.common;

import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.RowProcessor;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Date;
import java.sql.Ref;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.RowId;
import java.sql.SQLException;
import java.sql.SQLXML;
import java.sql.Struct;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DbUtils 工具 —— 下划线列名自动映射到驼峰 Java Bean 字段
 *
 * 关键：不用 BeanProcessor（MySQL 8 Connector 返回 LocalDateTime 而
 *      BeanProcessor 只接受 java.util.Date，会抛 "Cannot set createTime"）
 *      而是自己用 ResultSet 里的旧 JDBC 方法（getTimestamp / getDate）读值，
 *      然后反射调 setter —— java.sql.Timestamp/Date 都是 java.util.Date 子类，
 *      直接可以塞进 Model 的 Date 字段。
 *
 * 用法：
 *   DbBeanHandler.list(Book.class) → 替代 new BeanListHandler<>(Book.class)
 *   DbBeanHandler.one(Book.class)  → 替代 new BeanHandler<>(Book.class)
 */
public class DbBeanHandler {

    /** 下划线 → 驼峰 */
    public static String toCamel(String underscore) {
        if (underscore == null) return null;
        StringBuilder sb = new StringBuilder();
        boolean upperNext = false;
        for (int i = 0; i < underscore.length(); i++) {
            char c = underscore.charAt(i);
            if (c == '_') { upperNext = true; continue; }
            sb.append(upperNext ? Character.toUpperCase(c) : Character.toLowerCase(c));
            upperNext = false;
        }
        return sb.toString();
    }

    /** 从 ResultSet 第 col 列取值，做 JDBC 类型→Java Bean 字段类型 转换 */
    private static Object readCol(ResultSet rs, ResultSetMetaData meta, int col) throws SQLException {
        int sqlType = meta.getColumnType(col);
        Object v;
        switch (sqlType) {
            case Types.BIT:
            case Types.BOOLEAN:
                v = rs.getBoolean(col);
                return rs.wasNull() ? null : v;
            case Types.TINYINT:
            case Types.SMALLINT:
                v = rs.getObject(col);
                return v; // MySQL 可能返回 Integer
            case Types.INTEGER:
                v = rs.getInt(col);
                return rs.wasNull() ? null : v;
            case Types.BIGINT:
                v = rs.getLong(col);
                return rs.wasNull() ? null : v;
            case Types.FLOAT:
            case Types.REAL:
                v = rs.getFloat(col);
                return rs.wasNull() ? null : v;
            case Types.NUMERIC:
            case Types.DECIMAL:
                v = rs.getObject(col);
                return v; // BigDecimal 原值
            case Types.DOUBLE:
                v = rs.getDouble(col);
                return rs.wasNull() ? null : v;
            case Types.CHAR:
            case Types.VARCHAR:
            case Types.LONGVARCHAR:
            case Types.NCHAR:
            case Types.NVARCHAR:
            case Types.LONGNVARCHAR:
                return rs.getString(col);
            case Types.DATE:
                v = rs.getDate(col);
                return rs.wasNull() ? null : v; // java.sql.Date → java.util.Date 子类
            case Types.TIME:
                v = rs.getTime(col);
                return rs.wasNull() ? null : v;
            case Types.TIMESTAMP:
                v = rs.getTimestamp(col);
                return rs.wasNull() ? null : v; // java.sql.Timestamp → java.util.Date 子类
            case Types.BINARY:
            case Types.VARBINARY:
            case Types.LONGVARBINARY:
                v = rs.getBytes(col);
                return rs.wasNull() ? null : v;
            case Types.BLOB:  return rs.getBlob(col);
            case Types.CLOB:  return rs.getClob(col);
            case Types.ARRAY: return rs.getArray(col);
            case Types.REF:   return rs.getRef(col);
            case Types.STRUCT:return rs.getObject(col);
            case Types.ROWID: return rs.getRowId(col);
            case Types.SQLXML:return rs.getSQLXML(col);
            default:          return rs.getObject(col);
        }
    }

    /**
     * 核心：把 ResultSet 当前行 → Bean
     * 直接反射调 setter，按列别名（驼峰）匹配属性
     */
    @SuppressWarnings("unchecked")
    private static <T> T rowToBean(ResultSet rs, Class<T> type) throws SQLException {
        try {
            T bean = type.getDeclaredConstructor().newInstance();
            ResultSetMetaData meta = rs.getMetaData();
            int n = meta.getColumnCount();
            for (int i = 1; i <= n; i++) {
                String colName = meta.getColumnLabel(i);
                String prop = toCamel(colName);
                Object val = readCol(rs, meta, i);
                if (val == null) continue;

                // 找 setter
                String setterName = "set" + prop.substring(0,1).toUpperCase() + prop.substring(1);
                Method setter = findSetter(type, setterName);
                if (setter == null) continue;

                // 类型适配
                Object converted = convert(val, setter.getParameterTypes()[0]);
                if (converted == null) continue;
                setter.invoke(bean, converted);
            }
            return bean;
        } catch (NoSuchMethodException | InstantiationException |
                 IllegalAccessException | InvocationTargetException e) {
            throw new SQLException("构建 Bean 失败：" + e.getMessage(), e);
        }
    }

    private static Method findSetter(Class<?> type, String name) {
        for (Method m : type.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 1) return m;
        }
        return null;
    }

    /** 把 JDBC 读出的值 → Bean setter 参数期望的类型 */
    private static Object convert(Object val, Class<?> target) {
        if (val == null) return null;
        // 完全匹配 或 val 是 target 子类 → 直接用
        if (target.isInstance(val)) return val;

        // java.sql.Timestamp / java.sql.Date / java.sql.Time → java.util.Date
        if (target == java.util.Date.class || target == Date.class || target == Timestamp.class || target == Time.class) {
            if (val instanceof Timestamp) {
                if (target == Date.class) return new Date(((Timestamp) val).getTime());
                if (target == Time.class) return new Time(((Timestamp) val).getTime());
                return val; // Timestamp 直接塞 Date 字段也可以（子类）
            }
            if (val instanceof Date)    return val;
            if (val instanceof Time)    return val;
            if (val instanceof LocalDateTime) {
                return Timestamp.valueOf((LocalDateTime) val);
            }
            if (val instanceof LocalDate) {
                return Date.valueOf((LocalDate) val);
            }
        }

        // String → 各种数值
        if (val instanceof String) {
            String s = (String) val;
            if (target == int.class || target == Integer.class)    return Integer.parseInt(s);
            if (target == long.class || target == Long.class)      return Long.parseLong(s);
            if (target == double.class || target == Double.class)  return Double.parseDouble(s);
            if (target == float.class || target == Float.class)    return Float.parseFloat(s);
            if (target == short.class || target == Short.class)    return Short.parseShort(s);
            if (target == byte.class || target == Byte.class)      return Byte.parseByte(s);
            if (target == boolean.class || target == Boolean.class) return Boolean.parseBoolean(s);
        }

        // BigDecimal → Double
        if (val instanceof BigDecimal) {
            BigDecimal bd = (BigDecimal) val;
            if (target == double.class || target == Double.class) return bd.doubleValue();
            if (target == float.class  || target == Float.class)  return bd.floatValue();
            if (target == int.class    || target == Integer.class) return bd.intValue();
            if (target == long.class   || target == Long.class)    return bd.longValue();
            if (target == short.class  || target == Short.class)   return bd.shortValue();
            if (target == byte.class   || target == Byte.class)    return bd.byteValue();
            if (target == String.class) return bd.toPlainString();
        }

        // Integer/Long/Float → 另一数值类型
        if (val instanceof Number) {
            Number num = (Number) val;
            if (target == int.class    || target == Integer.class) return num.intValue();
            if (target == long.class   || target == Long.class)    return num.longValue();
            if (target == double.class || target == Double.class)  return num.doubleValue();
            if (target == float.class  || target == Float.class)   return num.floatValue();
            if (target == short.class  || target == Short.class)  return num.shortValue();
            if (target == byte.class   || target == Byte.class)    return num.byteValue();
            if (target == BigDecimal.class) return BigDecimal.valueOf(num.doubleValue());
        }

        return val; // 兜底：尝试直接 set
    }

    /**
     * RowProcessor —— 完全自己来，不依赖 BeanProcessor
     */
    public static class CamelRowProcessor implements RowProcessor {
        @Override
        public Object[] toArray(ResultSet rs) throws SQLException {
            return BasicRowProcessor.instance().toArray(rs);
        }

        @Override
        public <T> T toBean(ResultSet rs, Class<? extends T> type) throws SQLException {
            return rowToBean(rs, type);
        }

        @Override
        public <T> List<T> toBeanList(ResultSet rs, Class<? extends T> type) throws SQLException {
            List<T> results = new ArrayList<>();
            while (rs.next()) {
                results.add(rowToBean(rs, type));
            }
            return results;
        }

        @Override
        public Map<String, Object> toMap(ResultSet rs) throws SQLException {
            Map<String, Object> map = new HashMap<>();
            ResultSetMetaData meta = rs.getMetaData();
            int n = meta.getColumnCount();
            for (int i = 1; i <= n; i++) {
                map.put(meta.getColumnLabel(i), rs.getObject(i));
            }
            return map;
        }
    }

    /** 单条 BeanHandler */
    public static <T> BeanHandler<T> one(Class<T> type) {
        return new BeanHandler<>(type, new CamelRowProcessor());
    }

    /** 列表 BeanListHandler */
    public static <T> BeanListHandler<T> list(Class<T> type) {
        return new BeanListHandler<>(type, new CamelRowProcessor());
    }
}
