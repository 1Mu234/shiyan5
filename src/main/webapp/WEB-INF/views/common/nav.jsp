<%--
  公共导航栏（所有业务页面 include）
  从 session 拿当前登录用户，显示"你好 xxx + 退出登录"
  未登录 AuthFilter 已拦截，这里默认有 LOGIN_USER
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    Object user = session.getAttribute("LOGIN_USER");
    request.setAttribute("currentUser", user);
%>
<div class="nav-bar" style="display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; padding:10px 16px; background:#f0f4f8; border-radius:6px;">
    <div>
        <a class="btn btn-success" style="padding:6px 12px;" href="${pageContext.request.contextPath}/">🏠 首页</a>
        <a class="btn" style="padding:6px 12px;" href="${pageContext.request.contextPath}/book">📚 图书</a>
        <a class="btn" style="padding:6px 12px;" href="${pageContext.request.contextPath}/reader">👤 读者</a>
        <a class="btn" style="padding:6px 12px;" href="${pageContext.request.contextPath}/borrow">📖 借阅</a>
    </div>
    <div style="font-size:14px;">
        <c:if test="${currentUser != null}">
            <span>你好，<b>${currentUser.realName != null ? currentUser.realName : currentUser.username}</b></span>
            &nbsp;|&nbsp;
            <a href="${pageContext.request.contextPath}/login?action=logout" style="color:#c62828; text-decoration:none;">🚪 退出</a>
        </c:if>
    </div>
</div>
