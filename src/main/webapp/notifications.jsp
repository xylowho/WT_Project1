<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ include file="WEB-INF/views/common/header.jspf" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Notifications - SkillSwap</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="resources/css/custom.css" rel="stylesheet">
            <style>
                    .page-header {
                    padding: 2rem 0;
                    background: linear-gradient(135deg, #F8FAFC 0%, #F0F4F8 100%);
                    <%@ page contentType="text/html;charset=UTF-8" language="java" %><%@ include file="WEB-INF/views/common/header.jspf" %><!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Notifications</title></head><body><div class="container mt-5"><div class="alert alert-info">Notifications are now available via the bell icon in the header. Click the bell to view recent notifications. </div><p><a href="<%=request.getContextPath()%>/dashboard.jsp">Return to dashboard</a></p></div><%@ include file="WEB-INF/views/common/footer.jspf" %></body></html>