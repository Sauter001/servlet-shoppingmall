<%@ page contentType="text/html;charset=UTF-8" language="java" trimDirectiveWhitespaces="true" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core" %>

<html>
<head>
    <title>Error Page</title>
</head>
<body>

<table>
    <tbody>
    <tr>
        <th>status_code</th>
        <td>
            <%=request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE)%>
        </td>
    </tr>
    <tr>
        <th>message</th>
        <td>
            <%=request.getAttribute(RequestDispatcher.ERROR_MESSAGE)%>
        </td>
    </tr>
    <tr>
        <th>exception</th>
        <td>
            <%=request.getAttribute("exception") != null ? request.getAttribute("exception") : ""%>
        </td>
    </tr>
    <tr>
        <th>request_uri</th>
        <td>
            <%=request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) == null
                    ? request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI)
                    : request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI)%>
        </td>
    </tr>
    </tbody>
</table>
</body>
</html>