<%--
  新增图书表单页
  同样使用 javax JSTL URI
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增图书</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>➕ 新增图书</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <%-- 错误提示 --%>
    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/book" method="post">
        <input type="hidden" name="action" value="add">

        <div class="form-group">
            <label>书名 <span class="required">*</span></label>
            <input type="text" name="title" required placeholder="请输入书名">
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>作者</label>
                <input type="text" name="author" placeholder="作者姓名">
            </div>
            <div class="form-group">
                <label>ISBN</label>
                <input type="text" name="isbn" placeholder="如：978-7-111-12345-6">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>出版社</label>
                <input type="text" name="publisher" placeholder="出版社名称">
            </div>
            <div class="form-group">
                <label>出版日期</label>
                <input type="date" name="publishDate">
            </div>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label>价格 (¥)</label>
                <input type="number" name="price" step="0.01" min="0" placeholder="0.00">
            </div>
            <div class="form-group">
                <label>库存</label>
                <input type="number" name="stock" min="0" value="0">
            </div>
        </div>

        <div class="form-group">
            <label>图书简介</label>
            <textarea name="description" rows="4" placeholder="图书内容简介..."></textarea>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-success">💾 保存</button>
            <a class="btn" href="${pageContext.request.contextPath}/book">↩️ 返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
