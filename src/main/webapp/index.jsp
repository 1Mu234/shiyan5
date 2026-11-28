<%-- 首页直接跳转到图书列表 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% response.sendRedirect(request.getContextPath() + "/book"); %>
