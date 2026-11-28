package org.example.common;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Web 应用生命周期监听器
 * 应用启动时初始化 Druid 连接池，销毁时关闭
 *
 * 使用 @WebListener（Servlet 3.0+ 注解），也可在 web.xml 中声明
 * 这里两者都做了（web.xml 有配置），属于冗余但无害
 *
 * JavaEE8 验证点：
 *   - 必须是 javax.servlet.ServletContextListener，不能是 jakarta
 */
@WebListener
public class DbInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========== Library WebApp 启动 ==========");
        try {
            DbManager.init();
        } catch (Exception e) {
            // 连接池初始化失败 → 不要让应用挂掉！
            // 用户可能还没建库，允许应用先起来，访问数据时再报友好错误
            System.err.println("[警告] 数据库连接池初始化失败：" + e.getMessage());
            System.err.println("[提示] 请确认已执行 sql/init.sql 建库，"
                             + "并检查 src/main/resources/db.properties 中的账号密码");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DbManager.close();
        System.out.println("========== Library WebApp 销毁 ==========");
    }
}
