<%--
  欢迎首页
  AuthFilter 放行 /index.jsp，这里可以直接访问
  但业务管理页要登录，首页作为门户展示登录入口
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    Object user = session.getAttribute("LOGIN_USER");
    request.setAttribute("currentUser", user);
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>图书管理系统 - 欢迎</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
    <style>
        .welcome { text-align: center; padding: 40px 0; }
        .welcome h1 { font-size: 30px; border:none; }
        .modules { display:flex; gap:20px; margin-top:30px; flex-wrap:wrap; justify-content:center; }
        .module-card {
            flex:1; min-width:180px; max-width:240px;
            border:1px solid #e0e0e0; border-radius:8px;
            padding:24px; text-decoration:none; color:#333;
            transition: all 0.2s;
        }
        .module-card:hover { border-color:#1a73e8; box-shadow:0 4px 16px rgba(26,115,232,0.15); }
        .module-card .icon { font-size: 40px; margin-bottom: 8px; }
        .module-card h3 { margin: 8px 0; color:#1a73e8; }
        .module-card p { color:#888; font-size:13px; }
    </style>
</head>
<body>
<div class="container welcome">
    <c:if test="${currentUser != null}">
        <div style="text-align:right; font-size:14px;">
            你好，<b>${currentUser.realName != null ? currentUser.realName : currentUser.username}</b>
            &nbsp;|&nbsp;
            <a href="${pageContext.request.contextPath}/login?action=logout" style="color:#c62828;">🚪 退出</a>
        </div>
    </c:if>
    <c:if test="${currentUser == null}">
        <div style="text-align:right;">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/login">🔐 管理员登录</a>
        </div>
    </c:if>

    <h1>📚 图书借阅管理系统</h1>
    <p style="color:#888; margin-top:10px;">JavaEE8 / Servlet 4.0 / JSP / DbUtils / Druid / MySQL</p>

    <div class="modules">
        <a class="module-card" href="${pageContext.request.contextPath}/book">
            <div class="icon">📚</div>
            <h3>图书管理</h3>
            <p>图书增删改查、按关键字搜索</p>
        </a>
        <a class="module-card" href="${pageContext.request.contextPath}/reader">
            <div class="icon">👤</div>
            <h3>读者管理</h3>
            <p>读者登记、停用、搜索</p>
        </a>
        <a class="module-card" href="${pageContext.request.contextPath}/borrow">
            <div class="icon">📖</div>
            <h3>借阅登记</h3>
            <p>借阅/归还、库存自动变更</p>
        </a>
    </div>
</div>
</body>
</html>
