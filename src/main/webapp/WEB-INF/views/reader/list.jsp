<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>读者列表</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>👤 读者管理</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <form class="search-form" action="${pageContext.request.contextPath}/reader" method="get">
        <input type="text" name="keyword" value="${keyword}" placeholder="输入姓名或借书证号搜索...">
        <button type="submit">🔍 搜索</button>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/reader?action=add">➕ 新增读者</a>
        <a class="btn" href="${pageContext.request.contextPath}/reader">↩️ 全部</a>
    </form>

    <table class="book-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>姓名</th>
            <th>借书证号</th>
            <th>性别</th>
            <th>电话</th>
            <th>邮箱</th>
            <th>状态</th>
            <th>登记时间</th>
            <th style="text-align:center">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty readers}">
            <tr><td colspan="9" class="empty">暂无读者数据</td></tr>
        </c:if>
        <c:forEach items="${readers}" var="r">
            <tr>
                <td>${r.id}</td>
                <td class="title">${r.name}</td>
                <td>${r.cardNo}</td>
                <td>${r.gender}</td>
                <td>${r.phone}</td>
                <td>${r.email}</td>
                <td>
                    <c:choose>
                        <c:when test="${r.status == 1}"><span class="badge badge-ok">正常</span></c:when>
                        <c:otherwise><span class="badge badge-warn">停用</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${r.createTime}</td>
                <td style="text-align:center; white-space:nowrap;">
                    <a class="btn" href="${pageContext.request.contextPath}/reader?action=edit&id=${r.id}">✏️ 编辑</a>
                    <form style="display:inline;" method="post"
                          action="${pageContext.request.contextPath}/reader"
                          onsubmit="return confirm('确认删除读者《${r.name}》？');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id"    value="${r.id}">
                        <button type="submit" class="btn btn-danger">🗑️ 删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <p class="footer">共 ${readers.size()} 条记录</p>
</div>
</body>
</html>
