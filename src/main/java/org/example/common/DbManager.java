package org.example.common;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.util.Properties;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Druid 连接池管理器（单例）
 *
 * 使用方式：
 *   DataSource ds = DbManager.getDataSource();
 *   try (Connection conn = ds.getConnection()) { ... }
 *
 * JavaEE8 兼容性说明：
 *   - DataSource 来自 javax.sql（JDBC 4.2 / JavaEE8），非 jakarta
 *   - Druid 1.2.x 是纯 JDBC 连接池，与 Tomcat9/10/11 都兼容
 */
public class DbManager {

    private static volatile DataSource dataSource;

    private DbManager() {}

    /** 应用启动时调用一次（在 DbInitListener 中） */
    public static synchronized void init() {
        if (dataSource != null) return;
        try {
            Properties props = new Properties();
            props.put("driverClassName", DbConfig.getDriver());
            props.put("url",            DbConfig.getUrl());
            props.put("username",       DbConfig.getUsername());
            props.put("password",       DbConfig.getPassword());
            props.put("initialSize",    DbConfig.getInitialSize());
            props.put("maxActive",      DbConfig.getMaxActive());
            props.put("minIdle",        DbConfig.getMinIdle());
            props.put("maxWait",        DbConfig.getMaxWait());

            dataSource = DruidDataSourceFactory.createDataSource(props);
            System.out.println("[DbManager] Druid 连接池初始化成功 ✅");
        } catch (Exception e) {
            throw new RuntimeException("[DbManager] 连接池初始化失败 ❌ → " + e.getMessage(), e);
        }
    }

    public static DataSource getDataSource() {
        if (dataSource == null) init();
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /** 应用关闭时释放（可选，Druid 注册了 shutdown hook 会自动关） */
    public static void close() {
        if (dataSource instanceof DruidDataSource) {
            ((DruidDataSource) dataSource).close();
            System.out.println("[DbManager] Druid 连接池已关闭");
        }
    }
}
