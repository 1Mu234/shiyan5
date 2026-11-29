<%--
  图书列表页 —— Phase2 加操作列 + 搜索同时匹配书名/作者
  JSTL taglib 使用 javax URI（Tomcat9 / JavaEE8 正确）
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
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <%-- 搜索栏 —— 一个输入框同时匹配书名 + 作者 --%>
    <form class="search-form" action="${pageContext.request.contextPath}/book" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="输入书名或作者关键字搜索...">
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
            <th style="text-align:center">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty books}">
            <tr><td colspan="9" class="empty">暂无图书数据</td></tr>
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
                <td style="text-align:center; white-space:nowrap;">
                    <a class="btn" href="${pageContext.request.contextPath}/book?action=edit&id=${b.id}">✏️ 编辑</a>
                    <form style="display:inline;" method="post"
                          action="${pageContext.request.contextPath}/book"
                          onsubmit="return confirm('确认删除《${b.title}》？此操作不可恢复。');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id"    value="${b.id}">
                        <button type="submit" class="btn btn-danger">🗑️ 删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <p class="footer">共 ${books.size()} 条记录</p>
</div>
</body>
</html>
