<%--
  图书列表页
  JSTL taglib 验证：
    http://java.sun.com/jsp/jstl/core  →  Tomcat9 (javax) 正确 ✅
    http://jakarta.servlet.jsp.jstl.core → Tomcat10+ (jakarta) ❌  禁止！
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>图书管理系统 - 图书列表</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>📚 图书管理系统</h1>

    <%-- 搜索栏 --%>
    <form class="search-form" action="${pageContext.request.contextPath}/book" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="按书名搜索...">
        <button type="submit">🔍 搜索</button>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/book?action=add">➕ 新增图书</a>
        <a class="btn" href="${pageContext.request.contextPath}/book">↩️ 全部</a>
    </form>

    <%-- 表格 --%>
    <table class="book-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>书名</th>
            <th>作者</th>
            <th>ISBN</th>
            <th>出版社</th>
            <th>价格</th>
            <th>库存</th>
            <th>出版日期</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty books}">
            <tr><td colspan="8" class="empty">暂无图书数据</td></tr>
        </c:if>
        <c:forEach items="${books}" var="b">
            <tr>
                <td>${b.id}</td>
                <td class="title">${b.title}</td>
                <td>${b.author}</td>
                <td>${b.isbn}</td>
                <td>${b.publisher}</td>
                <td>¥${b.price}</td>
                <td>
                    <c:choose>
                        <c:when test="${b.stock == 0}"><span class="badge badge-warn">缺货</span></c:when>
                        <c:when test="${b.stock < 5}"><span class="badge badge-warn">${b.stock}</span></c:when>
                        <c:otherwise><span class="badge badge-ok">${b.stock}</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${b.publishDate}</td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <p class="footer">共 ${books.size()} 条记录</p>
</div>
</body>
</html>
