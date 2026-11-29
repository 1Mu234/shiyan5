<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>借阅登记</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>➕ 借阅登记</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <% if (request.getAttribute("errorMsg") != null) { %>
        <div class="alert alert-error">⚠️ ${errorMsg}</div>
    <% } %>

    <form class="form" action="${pageContext.request.contextPath}/borrow" method="post">
        <input type="hidden" name="action" value="borrow">

        <div class="form-group">
            <label>选择图书 <span class="required">*</span></label>
            <select name="bookId" required>
                <option value="">请选择图书</option>
                <c:forEach items="${books}" var="b">
                    <option value="${b.id}"
                        <c:if test="${preBookId == b.id}">selected</c:if>>
                        ${b.title}（库存:${b.stock}）
                    </option>
                </c:forEach>
            </select>
            <c:if test="${empty books}">
                <p style="color:#c62828;margin-top:8px;">❌ 暂无图书，请先去 <a href="${pageContext.request.contextPath}/book">图书管理</a> 新增</p>
            </c:if>
        </div>

        <div class="form-group">
            <label>选择读者 <span class="required">*</span></label>
            <select name="readerId" required>
                <option value="">请选择读者</option>
                <c:forEach items="${readers}" var="r">
                    <option value="${r.id}">${r.name}（${r.cardNo}）</option>
                </c:forEach>
            </select>
            <c:if test="${empty readers}">
                <p style="color:#c62828;margin-top:8px;">❌ 暂无读者，请先去 <a href="${pageContext.request.contextPath}/reader">读者管理</a> 新增</p>
            </c:if>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-success">📖 确认借出</button>
            <a class="btn" href="${pageContext.request.contextPath}/borrow">↩️ 返回借阅记录</a>
        </div>
    </form>
</div>
</body>
</html>
