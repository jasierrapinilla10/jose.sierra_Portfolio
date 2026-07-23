<%@ page import="java.sql.*, javax.servlet.*, javax.servlet.http.*" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String nombreUsuario = (String) session.getAttribute("usuario");

    if (nombreUsuario == null) {
        response.sendRedirect("login.html");
        return;
    }

    Connection conexion = null;
    PreparedStatement stmtUsuario = null;
    PreparedStatement stmtPedidos = null;
    ResultSet rsUsuario = null;
    ResultSet rsPedidos = null;

    String correo = "";
    int usuarioId = 0;
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Mi perfil | ElectroShop</title>
  <link rel="stylesheet" href="Css/perfil.css">
  <style>
    .boton-top {
      position: absolute;
      top: 20px;
      padding: 10px 20px;
      font-size: 15px;
      border: none;
      border-radius: 8px;
      cursor: pointer;
      color: white;
      transition: background 0.3s ease;
    }
    .izquierda {
      left: 20px;
      background-color: #007BFF;
    }
    .derecha {
      right: 20px;
      background-color: #36aa40;
    }
  </style>
</head>
<body>
  <a href="Index.html">
    <button class="boton-top izquierda">Volver a la tienda</button>
  </a>

  <form method="post" action="cerrarSesion.jsp" style="margin: 0;">
    <button type="submit" class="boton-top derecha">Cerrar sesión</button>
  </form>

  <div class="contenedor-perfil">
    <%
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection("jdbc:mysql://localhost:3306/electroshop", "root", "");

            stmtUsuario = conexion.prepareStatement("SELECT id, correo FROM usuarios WHERE nombre = ?");
            stmtUsuario.setString(1, nombreUsuario);
            rsUsuario = stmtUsuario.executeQuery();

            if (rsUsuario.next()) {
                usuarioId = rsUsuario.getInt("id");
                correo = rsUsuario.getString("correo");
            } else {
                throw new Exception("Usuario no encontrado.");
            }
    %>
    <div class="info-usuario">
      <h2>Información del usuario</h2>
      <p><strong>Nombre:</strong> <%= nombreUsuario %></p>
      <p><strong>Correo:</strong> <%= correo %></p>
    </div>

    <div class="historial">
      <h2>Historial de pedidos</h2>
    <%
        stmtPedidos = conexion.prepareStatement("SELECT * FROM pedidos WHERE usuario_id = ?");
        stmtPedidos.setInt(1, usuarioId);
        rsPedidos = stmtPedidos.executeQuery();

        boolean hayPedidos = false;

        while (rsPedidos.next()) {
            hayPedidos = true;
    %>
        <div class="pedido">
          <p><strong>Pedido:</strong> #EP<%= rsPedidos.getInt("id") %></p>
          <p><strong>Fecha:</strong> <%= rsPedidos.getString("fecha") %></p>
          <p><strong>Total:</strong> US$<%= rsPedidos.getString("total") %></p>
          <p><strong>Estado:</strong> <%= rsPedidos.getString("estado") %></p>
        </div>
    <%
        }

        if (!hayPedidos) {
    %>
        <p>No tienes pedidos registrados aún.</p>
    <%
        }

        } catch (Exception e) {
    %>
        <p style='color:red;'>Error al cargar perfil: <%= e.getMessage() %></p>
    <%
        } finally {
            try { if (rsUsuario != null) rsUsuario.close(); } catch (Exception e) {}
            try { if (rsPedidos != null) rsPedidos.close(); } catch (Exception e) {}
            try { if (stmtUsuario != null) stmtUsuario.close(); } catch (Exception e) {}
            try { if (stmtPedidos != null) stmtPedidos.close(); } catch (Exception e) {}
            try { if (conexion != null) conexion.close(); } catch (Exception e) {}
        }
    %>
    </div>
  </div>
</body>
</html>
