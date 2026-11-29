<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增读者</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>➕ 新增读者</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/reader" method="post">
        <input type="hidden" name="action" value="add">

        <div class="form-row">
            <div class="form-group">
                <label>姓名 <span class="required">*</span></label>
                <input type="text" name="name" required placeholder="姓名">
            </div>
            <div class="form-group">
                <label>借书证号 <span class="required">*</span></label>
                <input type="text" name="cardNo" required placeholder="如 R20240005">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>性别</label>
                <select name="gender">
                    <option value="">请选择</option>
                    <option value="男">男</option>
                    <option value="女">女</option>
                </select>
            </div>
            <div class="form-group">
                <label>状态</label>
                <select name="status">
                    <option value="1" selected>正常</option>
                    <option value="0">停用</option>
                </select>
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>电话</label>
                <input type="text" name="phone" placeholder="手机号">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="email" name="email" placeholder="xxx@example.com">
            </div>
        </div>

        <div class="form-group">
            <label>住址</label>
            <input type="text" name="address" placeholder="联系地址">
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-success">💾 保存</button>
            <a class="btn" href="${pageContext.request.contextPath}/reader">↩️ 返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
