package org.example.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 数据库配置加载器
 * 从 classpath 下的 db.properties 读取 JDBC / Druid 参数
 *
 * 纯 JavaEE8 写法 —— 不依赖 Spring，不依赖 Jakarta
 */
public class DbConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DbConfig.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new RuntimeException("找不到 db.properties，请放到 src/main/resources/ 下");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException("加载 db.properties 失败", e);
        }
    }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static String getDriver()        { return get("driverClassName"); }
    public static String getUrl()           { return get("url"); }
    public static String getUsername()      { return get("username"); }
    public static String getPassword()      { return get("password"); }
    public static String getInitialSize()   { return get("initialSize"); }
    public static String getMaxActive()     { return get("maxActive"); }
    public static String getMinIdle()       { return get("minIdle"); }
    public static String getMaxWait()       { return get("maxWait"); }
}
