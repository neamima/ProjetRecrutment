<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Redirection automatique vers la servlet de login
    response.sendRedirect(request.getContextPath() + "/login");
%>