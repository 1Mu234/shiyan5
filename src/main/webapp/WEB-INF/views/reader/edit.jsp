<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>编辑读者</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>✏️ 编辑读者 —— ${reader.name}</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/reader" method="post">
        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="id"     value="${reader.id}">

        <div class="form-row">
            <div class="form-group">
                <label>姓名 <span class="required">*</span></label>
                <input type="text" name="name" required value="${reader.name}">
            </div>
            <div class="form-group">
                <label>借书证号 <span class="required">*</span></label>
                <input type="text" name="cardNo" required value="${reader.cardNo}">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>性别</label>
                <select name="gender">
                    <option value="">请选择</option>
                    <option value="男" <c:if test="${reader.gender=='男'}">selected</c:if>>男</option>
                    <option value="女" <c:if test="${reader.gender=='女'}">selected</c:if>>女</option>
                </select>
            </div>
            <div class="form-group">
                <label>状态</label>
                <select name="status">
                    <option value="1" <c:if test="${reader.status==1}">selected</c:if>>正常</option>
                    <option value="0" <c:if test="${reader.status==0}">selected</c:if>>停用</option>
                </select>
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>电话</label>
                <input type="text" name="phone" value="${reader.phone}">
            </div>
            <div class="form-group">
                <label>邮箱</label>
                <input type="email" name="email" value="${reader.email}">
            </div>
        </div>

        <div class="form-group">
            <label>住址</label>
            <input type="text" name="address" value="${reader.address}">
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-success">💾 保存修改</button>
            <a class="btn" href="${pageContext.request.contextPath}/reader">↩️ 返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
