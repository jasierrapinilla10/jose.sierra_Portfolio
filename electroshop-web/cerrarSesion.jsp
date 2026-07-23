<%-- Invalidar la sesión del usuario --%>
<% 
    session.invalidate();  // Finaliza la sesión activa del usuario
    response.sendRedirect("login.html");  // Redirige al usuario a la página de login
%>
