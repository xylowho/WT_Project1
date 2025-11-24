<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
        <title>SkillSwap - Redirect</title>
    </head>

    <body>
        <%
    // Redirect to login page
    response.sendRedirect(request.getContextPath() + "/login.jsp");
%>
    </body>

    </html>
