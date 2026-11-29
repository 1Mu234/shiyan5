# DEPLOY —— 图书管理系统部署指南

> **读者假设**：你刚拿到这个项目目录，没有任何上下文，
> 只需要按本文档一步一步操作就能把系统跑起来。
> 本文档覆盖 Windows 和 macOS / Linux。

---

## 1. 项目是什么

- 一个**Java Web**（不是 Spring Boot 内嵌 Tomcat，是**打 WAR 包 → 部署到外部 Tomcat9**）的图书借阅管理系统。
- **技术栈**：Java 8、Servlet 4.0（JavaEE8 `javax.*`，**不是** Jakarta）、JSP、MyBatis-Lite 的 Apache DbUtils、Alibaba Druid 连接池、MySQL 8。
- **功能**：图书增删改查（书名/作者关键字搜索）、读者登记、借阅登记（事务内自动减库存+写记录）、归还登记（事务内自动加库存）、Filter + Session 登录鉴权。
- **WAR 包名**：`library.war`（打包时固定的，见 `pom.xml` 的 `<finalName>library</finalName>`）。
- **默认访问路径**：`http://localhost:8080/library/`（8080 是 Tomcat 默认端口；若 Tomcat 改了端口，URL 跟着改）。
- **默认管理员**：账号 `admin`、密码 `123456`（MD5 存库，见 `sql/init.sql`）。

---

## 2. 环境前提（必须全部就绪）

| 依赖 | 最低版本 | 推荐版本 | 说明 |
|---|---|---|---|
| **JDK** | 1.8（Java 8） | JDK 8 或 JDK 11 | `java -version` 显示 `1.8.x` 或 `11.x` 即可。**不要用 JDK 17+**（DbUtils + MySQL Connector 在 JDK 17 反射限制下可能报 InaccessibleObject）。 |
| **Maven** | 3.6 | 3.8 以上 | `mvn -v` 能出版本号就行，项目用 Maven 打包。 |
| **MySQL Server** | 8.0 | 8.0.x | **5.7 可能也能跑，但只在 8.0 测过**。utf8mb4 字符集。 |
| **Apache Tomcat** | 9.0 | 9.0.x | **必须 Tomcat9**。Tomcat10+ 用 Jakarta 命名空间，跟本项目 `javax.*` 不兼容。 |

### 2.1 检查方法（任选一种）

**命令行检查**（Windows PowerShell / cmd）：

```powershell
java -version     # 期望输出 1.8.x 或 11.x
mvn -v            # 期望有 Apache Maven 3.x
mysql --version   # 期望 8.0.x
```

macOS / Linux：

```bash
java -version && mvn -v && mysql --version
```

**没有 Tomcat？** 去 https://archive.apache.org/dist/tomcat/tomcat-9/ 下载 `apache-tomcat-9.0.xx.tar.gz`（mac/Linux）或 `apache-tomcat-9.0.xx-windows-x64.zip`（Windows），解压到任意目录，记一下解压后的路径（下文称为 `$TOMCAT_HOME`）。

**没有 MySQL？** Windows 上可以用 Chocolatey 一键装：

```powershell
choco install mysql -y
# 装完后 cmd 执行：
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe" --initialize-insecure --console
# 设 root 密码、启动服务（Windows 服务面板搜 MySQL）
```

---

## 3. 数据库初始化（只做一次）

### 3.1 确认数据库连接参数

打开文件：

```
<项目根目录>\src\main\resources\db.properties
```

默认内容（**请按你的 MySQL 实际情况改**）：

```properties
url=jdbc:mysql://localhost:3306/library?useSSL=false&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
username=root
password=123456
```

- 如果你的 MySQL 端口不是 3306，改 `localhost:3306` 那段。
- 如果你的 root 密码不是 `123456`，改 `password=` 那行。
- **这个文件在打包时会被原样打进 WAR**，部署后 Tomcat 直接读它，所以改之前必须确定好。

### 3.2 执行初始化脚本

脚本位置：

```
<项目根目录>\sql\init.sql
```

它会：建库 `library` → 建 4 张表 `book` / `reader` / `borrow_record` / `user` → 插入测试数据 + 管理员账号。

**方式 A：命令行（最直接）**

Windows PowerShell：

```powershell
cd <项目根目录>
Get-Content -Raw sql\init.sql | & "mysql.exe" -uroot -p123456 --default-character-set=utf8mb4
```

如果命令行里找不到 `mysql.exe`，需要写全路径，例如：

```powershell
$sql = Get-Content -Raw "D:\javaee实验报告\shiyan5\sql\init.sql"
& "D:\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p123456 -e $sql
```

macOS / Linux：

```bash
cd <项目根目录>
mysql -uroot -p123456 --default-character-set=utf8mb4 < sql/init.sql
```

**方式 B：Navicat / DBeaver / MySQL Workbench**

打开工具，连上你的 MySQL，新建查询窗口，把 `sql/init.sql` 全选粘贴进去，点执行。

### 3.3 验证数据库

命令行跑一下，应该看到 4 张表、5 本书、4 个读者、1 个管理员：

```sql
USE library;
SHOW TABLES;
SELECT COUNT(*) FROM book;       -- 5
SELECT COUNT(*) FROM reader;     -- 4
SELECT COUNT(*) FROM borrow_record;   -- 0
SELECT COUNT(*) FROM user;       -- 1
```

---

## 4. 构建（打包 WAR）

```powershell
cd <项目根目录>
mvn clean package -DskipTests
```

- `-DskipTests`：项目没写单元测试，跳过省时间。
- 成功后看到 `BUILD SUCCESS`。
- 产物在：

```
<项目根目录>\target\library.war
```

如果没看到 `library.war`，检查 `pom.xml` 里的 `<finalName>` 是否为 `library`。

---

## 5. 部署到 Tomcat

### 5.1 部署方式（选一种，推荐第一种）

**方式 A：直接丢进 webapps 目录（最简单）**

把 `target/library.war` **复制**到 Tomcat 的 `webapps/` 目录：

```
$TOMCAT_HOME/webapps/library.war
```

Tomcat 启动时会**自动解压**成 `$TOMCAT_HOME/webapps/library/` 目录。后续代码改了要重新部署，直接覆盖 `library.war` 并删除解压出来的 `library/` 旧目录即可。

**方式 B：IDEA / IntelliJ 一键部署**（如果你是 IDEA 跑）

1. Run → Edit Configurations → + → Tomcat Server → Local。
2. Application server 选 Tomcat 9 那个解压目录。
3. 切到 "Deployment" 标签 → + → Artifact → 选 `shiyan5:war exploded`（exploded 模式改代码不用重新打包，**开发推荐**）。
4. Application context 填 `/library`（**必须斜杠开头**）。
5. 点三角 Run。

### 5.2 启动 Tomcat

**Windows（zip 解压版）**：

```powershell
$TOMCAT_HOME\bin\startup.bat
```

**Windows（choco install mysql 带的服务版）**：

```powershell
net start Tomcat9
```

**macOS / Linux**：

```bash
$TOMCAT_HOME/bin/startup.sh
```

启动后看 `$TOMCAT_HOME/logs/catalina.20xx-xx-xx.log`，**最后一行**应该是 `Server startup in xxxx ms`，没有 `SEVERE` 红色报错。

---

## 6. 验证访问

打开浏览器，依次访问：

| URL | 期望 |
|---|---|
| `http://localhost:8080/library/` | 出现"图书管理系统"欢迎页，右上角有 **🔐 管理员登录** 按钮 |
| `http://localhost:8080/library/book` | **被自动跳到 `/login`**（AuthFilter 拦截，未登录不许进业务页） |
| `http://localhost:8080/library/login` | 登录表单 |

登录：

- **账号**：`admin`
- **密码**：`123456`

登录成功后自动跳回首页（或你之前想访问的页面）。首页会出现 3 个模块卡片 + 右上角显示"你好，系统管理员 🚪 退出"。

登录后可用的 URL：

| 功能 | URL |
|---|---|
| 图书列表（搜索框支持"书名或作者关键字"） | `/book` |
| 新增图书 | `/book?action=add` |
| 编辑图书 | `/book?action=edit&id=5`（id 换成实际值）|
| 删除图书（POST，列表页按钮） | 列表行里的 🗑️ 删除 |
| 读者管理 | `/reader` |
| 借阅登记（选图书+读者） | `/borrow?action=borrow` |
| 借阅记录（含归还按钮） | `/borrow` |
| 退出登录 | `/login?action=logout` |

---

## 7. 常见问题（FAQ）

### Q1：Tomcat 启动就红，说端口 8080 被占了
改 Tomcat 的端口：打开 `$TOMCAT_HOME/conf/server.xml`，搜 `Connector port="8080"`，改成别的（比如 `8081`）。同时访问 URL 跟着改 `http://localhost:8081/library/`。

### Q2：访问 `/library/book` 跳登录页，但登录输 admin/123456 报 "Table 'library.user' doesn't exist"
数据库没初始化。去 `sql/init.sql` 重新跑一遍，见第 3 节。

### Q3：登录报 "Cannot set createTime: incompatible types, cannot java.time.LocalDateTime to java.util.Date"
老版本的 `DbBeanHandler` 没写进去（Phase5 之前的代码）。解决：拉最新代码 → `mvn clean package -DskipTests` → 重新部署 `library.war`。

### Q4：访问 `/library/xxx` 一直跳 `/login`，登录也失败
**两种可能**：
1. `db.properties` 里的 MySQL 用户名/密码不对，Tomcat 启动时连接不上 MySQL，`DbBeanHandler` 报连接异常 → 500 → AuthFilter 认为异常未处理直接拒。检查数据库能连通。
2. `user` 表是空的（手动删过）。重跑 `sql/init.sql`。

### Q5：借阅时报 "库存不足"
正常业务校验。直接去 `/book` 把库存改大一点（编辑页）。

### Q6：删除图书时报 "该图书存在未归还的借阅记录，无法删除"
正常业务校验。先去 `/borrow` 把相关记录归还，再回来删书。

### Q7：新建读者时报 "借书证号已存在"
`reader.card_no` 有唯一索引，换一个没被用过的卡号。

### Q8：`mvn clean package` 报 `mysql-connector-java` 下载不到
项目里写的是 `<mysql.connector.version>8.0.33</mysql.connector.version>`。
Maven 中央仓库旧坐标是 `mysql:mysql-connector-java:8.0.xx`，新坐标是 `com.mysql:mysql-connector-j:8.0.xx`。
如果你的 Maven settings.xml 被公司镜像拦了，可能一个都下不到。解决：
- 换一个有这些坐标的 mirror（阿里云 `https://maven.aliyun.com/repository/central` 肯定有）。
- 或者把 `pom.xml` 里 `<groupId>mysql</groupId>` 改成 `<groupId>com.mysql</groupId>` 然后再跑 `mvn package`。

### Q9：Tomcat 启动秒退（黑窗口一闪而过）
多半是 JAVA_HOME 没配。cmd 执行 `echo %JAVA_HOME%` 看有没有值，没有就配：
- 系统属性 → 环境变量 → 新建 JAVA_HOME 指向 JDK 根目录（不是 bin）。
- 确保 `%JAVA_HOME%\bin` 在 PATH 里（cmd 里能跑 `java -version`）。

### Q10：404 找不到页面
**context path 错了**。看浏览器地址栏是不是 `http://localhost:8080/xxx` 开头、没有 `/library`？
IDEA 的 Deployment 标签里 Application context 设成 `/library`。
或者 Tomcat 把 war 自动解压成的目录名不是 `library/` —— 看 `$TOMCAT_HOME/webapps/` 下到底生成了什么目录，访问 URL 的路径要跟目录名一致。

### Q11：CSS 没加载（页面光秃秃没样式）
看浏览器 F12 → Network，`/static/css/style.css` 返回 404 还是 200。
- 200 但内容是空的：WAR 打包有问题，重新 `mvn clean package`。
- 404：Context path 不对（和 Q10 一个根因）。

---

## 8. 目录结构速览

```
shiyan5/
├── pom.xml                          # Maven 配置（WAR 打包、依赖版本）
├── DEPLOY.md                        # 本文档
├── sql/
│   └── init.sql                     # 数据库初始化脚本（建库+建表+测试数据）
├── src/main/java/org/example/
│   ├── common/
│   │   ├── DbManager.java           # Druid 连接池（单例）
│   │   ├── DbConfig.java            # 从 db.properties 读 JDBC 参数
│   │   ├── DbBeanHandler.java       # 下划线→驼峰 + 日期类型兼容（关键！MySQL 8 必用）
│   │   ├── DbInitListener.java      # 应用启动时初始化连接池（@WebListener）
│   │   ├── EncodingFilter.java      # UTF-8 编码过滤器（@WebFilter）
│   │   └── AuthFilter.java          # 登录鉴权过滤器（@WebFilter("/*")）
│   ├── dao/
│   │   ├── BookDao.java             # 图书（增删改查+搜索+库存增减事务重载）
│   │   ├── ReaderDao.java           # 读者（增删改查+搜索+卡号唯一）
│   │   ├── BorrowRecordDao.java     # 借阅记录（增+归还事务重载+JOIN 查询）
│   │   └── UserDao.java             # 登录查询
│   ├── service/
│   │   ├── BookService.java         # 图书业务（校验、删除前查未归还）
│   │   ├── ReaderService.java       # 读者业务（卡号唯一、删除前查未归还）
│   │   ├── BorrowService.java       # ★ 借阅/归还（手动事务：开→校验→减库存/加库存→写记录→提交）
│   │   └── UserService.java         # 登录 MD5 校验
│   ├── servlet/
│   │   ├── BookServlet.java         # /book，action=add/edit/delete
│   │   ├── ReaderServlet.java       # /reader，action=add/edit/delete
│   │   ├── BorrowServlet.java       # /borrow，action=borrow/return
│   │   └── LoginServlet.java        # /login，action=logout
│   └── model/
│       ├── Book.java                # ★ 所有 Model 日期字段都是 java.util.Date，不要换成 LocalDateTime！
│       ├── Reader.java
│       ├── BorrowRecord.java        # 含 bookTitle/readerName 冗余展示字段
│       └── User.java
├── src/main/resources/
│   └── db.properties                # ★ 数据库连接参数（打包进 WAR，部署前改）
└── src/main/webapp/
    ├── index.jsp                    # 欢迎页（AuthFilter 放行）
    ├── WEB-INF/web.xml              # Servlet 4.0 配置（error-page 等）
    └── WEB-INF/views/
        ├── login.jsp
        ├── common/nav.jsp           # 公共导航栏（登录后显示用户+退出）
        ├── book/{list,add,edit}.jsp
        ├── reader/{list,add,edit}.jsp
        └── borrow/{list,form}.jsp
```

---

## 9. 一条命令的 Checklist（给开发自己也给运维）

```
# ① MySQL 跑着
mysql -uroot -p -e "SELECT 1 FROM library.book LIMIT 1;"
# ② 数据库初始化好
mysql -uroot -p < sql/init.sql
# ③ 打包
mvn clean package -DskipTests
# ④ 丢进 Tomcat
copy target\library.war $TOMCAT_HOME\webapps\
# ⑤ 起 Tomcat
$TOMCAT_HOME\bin\startup.bat
# ⑥ 浏览器验证
start http://localhost:8080/library/
# ⑦ 登录
# admin / 123456
# ⑧ 日志看一眼
type $TOMCAT_HOME\logs\catalina.$(Get-Date -Format yyyy-MM-dd).log
```
