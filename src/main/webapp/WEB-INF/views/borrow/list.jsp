<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>借阅记录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="container">
    <h1>📖 借阅管理</h1>
    <jsp:include page="/WEB-INF/views/common/nav.jsp"/>

    <div class="search-form">
        <a class="btn btn-success" href="${pageContext.request.contextPath}/borrow?action=borrow">➕ 新增借阅</a>
    </div>

    <table class="book-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>图书</th>
            <th>读者</th>
            <th>借出日期</th>
            <th>应还日期</th>
            <th>实际归还</th>
            <th>状态</th>
            <th style="text-align:center">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:if test="${empty records}">
            <tr><td colspan="8" class="empty">暂无借阅记录</td></tr>
        </c:if>
        <c:forEach items="${records}" var="r">
            <tr>
                <td>${r.id}</td>
                <td class="title">${r.bookTitle} <span style="color:#999;font-size:12px;">(ID:${r.bookId})</span></td>
                <td>${r.readerName} <span style="color:#999;font-size:12px;">(ID:${r.readerId})</span></td>
                <td><fmt:formatDate value="${r.borrowDate}" pattern="yyyy-MM-dd"/></td>
                <td><fmt:formatDate value="${r.dueDate}" pattern="yyyy-MM-dd"/></td>
                <td><fmt:formatDate value="${r.returnDate}" pattern="yyyy-MM-dd"/></td>
                <td>
                    <c:choose>
                        <c:when test="${r.status=='RETURNED'}"><span class="badge badge-ok">已归还</span></c:when>
                        <c:when test="${r.status=='OVERDUE'}"><span class="badge badge-warn">逾期未还</span></c:when>
                        <c:otherwise><span class="badge badge-warn">借阅中</span></c:otherwise>
                    </c:choose>
                </td>
                <td style="text-align:center; white-space:nowrap;">
                    <c:if test="${r.status!='RETURNED'}">
                        <form style="display:inline;" method="post"
                              action="${pageContext.request.contextPath}/borrow"
                              onsubmit="return confirm('确认归还该图书？');">
                            <input type="hidden" name="action" value="return">
                            <input type="hidden" name="id"    value="${r.id}">
                            <button type="submit" class="btn btn-success">↩️ 归还</button>
                        </form>
                    </c:if>
                    <c:if test="${r.status=='RETURNED'}">
                        <span style="color:#999">—</span>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <p class="footer">共 ${records.size()} 条记录</p>
</div>
</body>
</html>
