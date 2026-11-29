<%--
  登录页 —— Phase5 新增
  注意：AuthFilter 拦截 /login 时 doFilter 里放行了，不会死循环
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 图书管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
    <style>
        .login-box { max-width: 380px; margin: 80px auto; }
        .login-box h1 { text-align: center; }
    </style>
</head>
<body>
<div class="container login-box">
    <h1>🔐 图书管理系统</h1>

    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/login" method="post">
        <div class="form-group">
            <label>账号</label>
            <input type="text" name="username" required placeholder="默认：admin">
        </div>
        <div class="form-group">
            <label>密码</label>
            <input type="password" name="password" required placeholder="默认：123456">
        </div>
        <div class="form-actions" style="justify-content:center;">
            <button type="submit" class="btn btn-success" style="flex:1;">🚀 登 录</button>
        </div>
        <p class="footer" style="text-align:center; margin-top:16px;">默认账号 admin / 密码 123456</p>
    </form>
</div>
</body>
</html>
