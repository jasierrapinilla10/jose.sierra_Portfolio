<%@ page import="java.sql.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    // Recuperar los parámetros del formulario
    String nombre = request.getParameter("nombre");
    String correo = request.getParameter("correo");
    String contrasena = request.getParameter("contrasena");
    String confirmar = request.getParameter("confirmar");

    // Validar si las contraseñas coinciden
    if (!contrasena.equals(confirmar)) {
%>
<html>
<head>
  <title>Error</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      background: #f8d7da;
      color: #721c24;
      text-align: center;
      padding-top: 100px;
    }
    .box {
      background: #f1b0b7;
      padding: 30px;
      margin: auto;
      width: 60%;
      border-radius: 10px;
    }
    a {
      color: #721c24;
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <div class='box'>
    <h2>❌ Las contraseñas no coinciden</h2>
    <p><a href='register.jsp'>Volver al registro</a></p>
  </div>
</body>
</html>
<%
        return;
    }

    Connection conexion = null;
    PreparedStatement stmt = null;

    try {
        // Conexión a la base de datos
        Class.forName("com.mysql.cj.jdbc.Driver");
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3306/electroshop", "root", "");

        // Insertar nuevo usuario
        String sql = "INSERT INTO usuarios (nombre, correo, contraseña) VALUES (?, ?, ?)";
        stmt = conexion.prepareStatement(sql);
        stmt.setString(1, nombre);
        stmt.setString(2, correo);
        stmt.setString(3, contrasena); // ⚠ En un sistema real, debes hashear la contraseña

        int resultado = stmt.executeUpdate();

        if (resultado > 0) {
%>
<html>
<head>
  <title>Registro exitoso</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      background: #d4edda;
      color: #155724;
      text-align: center;
      padding-top: 100px;
    }
    .box {
      background: #c3e6cb;
      padding: 30px;
      margin: auto;
      width: 60%;
      border-radius: 10px;
    }
    a {
      color: #155724;
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <div class='box'>
    <h2>✅ Usuario registrado correctamente</h2>
    <a href="login.html">Iniciar sesión</a>
  </div>
</body>
</html>
<%
        } else {
%>
<html>
<head>
  <title>Error</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      background: #f8d7da;
      color: #721c24;
      text-align: center;
      padding-top: 100px;
    }
    .box {
      background: #f1b0b7;
      padding: 30px;
      margin: auto;
      width: 60%;
      border-radius: 10px;
    }
    a {
      color: #721c24;
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <div class='box'>
    <h2>❌ Error al registrar usuario</h2>
    <p><a href='register.jsp'>Volver al registro</a></p>
  </div>
</body>
</html>
<%
        }

    } catch (Exception e) {
%>
<html>
<head>
  <title>Error</title>
  <style>
    body {
      font-family: Arial, sans-serif;
      background: #f8d7da;
      color: #721c24;
      text-align: center;
      padding-top: 100px;
    }
    .box {
      background: #f1b0b7;
      padding: 30px;
      margin: auto;
      width: 60%;
      border-radius: 10px;
    }
    a {
      color: #721c24;
      text-decoration: underline;
    }
  </style>
</head>
<body>
  <div class='box'>
    <h2>❌ Error al registrar usuario</h2>
    <p>Detalle: <%= e.getMessage() %></p>
    <p><a href='register.jsp'>Volver al registro</a></p>
  </div>
</body>
</html>
<%
    } finally {
        try { if (stmt != null) stmt.close(); } catch (Exception e) {}
        try { if (conexion != null) conexion.close(); } catch (Exception e) {}
    }
%>
