<%--
  编辑图书表单页（Phase2 新增）
  数据由 Servlet getAttribute("book") 提前放入
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>编辑图书</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>✏️ 编辑图书 —— #${book.id}</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <%-- 错误提示 --%>
    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/book" method="post">
        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="id"     value="${book.id}">

        <div class="form-group">
            <label>书名 <span class="required">*</span></label>
            <input type="text" name="title" required value="${book.title}">
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>作者</label>
                <input type="text" name="author" value="${book.author}">
            </div>
            <div class="form-group">
                <label>ISBN</label>
                <input type="text" name="isbn" value="${book.isbn}">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>出版社</label>
                <input type="text" name="publisher" value="${book.publisher}">
            </div>
            <div class="form-group">
                <label>出版日期</label>
                <input type="date" name="publishDate"
                       value="<fmt:formatDate value="${book.publishDate}" pattern="yyyy-MM-dd"/>">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>价格 (¥)</label>
                <input type="number" name="price" step="0.01" min="0" value="${book.price}">
            </div>
            <div class="form-group">
                <label>库存</label>
                <input type="number" name="stock" min="0" value="${book.stock}">
            </div>
        </div>

        <div class="form-group">
            <label>图书简介</label>
            <textarea name="description" rows="4">${book.description}</textarea>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-success">💾 保存修改</button>
            <a class="btn" href="${pageContext.request.contextPath}/book">↩️ 返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
