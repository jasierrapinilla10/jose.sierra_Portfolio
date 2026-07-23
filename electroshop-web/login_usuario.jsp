<%@ page import="java.sql.*, javax.servlet.http.*, javax.servlet.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="true" %>

<%
    // Obtener los parámetros de correo y contraseña enviados desde el formulario de login
    String correo = request.getParameter("correo");
    String contrasena = request.getParameter("contrasena");

    Connection conexion = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
        // Establecer la conexión con la base de datos MySQL
        Class.forName("com.mysql.cj.jdbc.Driver");
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3306/electroshop", "root", "");

        // Consultar el usuario en la base de datos
        String sql = "SELECT * FROM usuarios WHERE correo = ?";
        stmt = conexion.prepareStatement(sql);
        stmt.setString(1, correo);
        rs = stmt.executeQuery();

        if (rs.next()) {
            String contrasenaDB = rs.getString("contraseña");
            String nombre = rs.getString("nombre");

            // Validación simple de la contraseña
            boolean contraseñaCorrecta = contrasena.equals(contrasenaDB);

            if (contraseñaCorrecta) {
                // Si la contraseña es correcta, iniciar sesión y redirigir al usuario
                session.setAttribute("usuario", nombre);
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="refresh" content="3;url=Index.html">
    <title>Bienvenido</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #e8f5e9;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .mensaje {
            background: #c8e6c9;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 0 15px rgba(0,0,0,0.2);
            text-align: center;
        }
        .mensaje h2 {
            color: #2e7d32;
        }
        .mensaje p {
            margin-top: 10px;
            color: #1b5e20;
        }
    </style>
</head>
<body>
    <div class="mensaje">
        <h2>✅ ¡Bienvenido, <%= nombre %>!</h2>
        <p>Redirigiendo a tu perfil...</p>
    </div>
</body>
</html>
<%
            } else {
%>
<!DOCTYPE html>
<html>
<head>
    <title>Error</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #ffebee;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .error {
            background: #ffcdd2;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 0 15px rgba(0,0,0,0.2);
            text-align: center;
        }
        .error h2 {
            color: #c62828;
        }
        .error a {
            display: inline-block;
            margin-top: 15px;
            text-decoration: none;
            color: #b71c1c;
            font-weight: bold;
        }
    </style>
</head>
<body>
    <div class="error">
        <h2>❌ Contraseña incorrecta</h2>
        <a href="login.html">Volver al login</a>
    </div>
</body>
</html>
<%
            }
        } else {
%>
<!DOCTYPE html>
<html>
<head>
    <title>Error</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #ffebee;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .error {
            background: #ffcdd2;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 0 15px rgba(0,0,0,0.2);
            text-align: center;
        }
        .error h2 {
            color: #c62828;
        }
        .error a {
            display: inline-block;
            margin-top: 15px;
            text-decoration: none;
            color: #b71c1c;
            font-weight: bold;
        }
    </style>
</head>
<body>
    <div class="error">
        <h2>❌ Usuario no encontrado</h2>
        <a href="login.html">Volver al login</a>
    </div>
</body>
</html>
<%
        }
    } catch (Exception e) {
        out.println("<p>Error: " + e.getMessage() + "</p>");
    } finally {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (stmt != null) stmt.close(); } catch (Exception e) {}
        try { if (conexion != null) conexion.close(); } catch (Exception e) {}
    }
%>
