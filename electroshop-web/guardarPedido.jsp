<%@ page import="java.sql.*, java.math.BigDecimal" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String nombreUsuario = (String) session.getAttribute("usuario");
    String[] nombresProductos = request.getParameterValues("producto[]");
    String[] cantidades = request.getParameterValues("cantidad[]");
    String[] precios = request.getParameterValues("precio[]");

    if (nombreUsuario == null || nombresProductos == null || cantidades == null || precios == null) {
%>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Error</title></head>
<body><p style="color:red;">Error: Faltan datos del pedido o sesión expirada.</p></body>
</html>
<%
        return;
    }

    Connection conexion = null;
    PreparedStatement stmtUsuario = null;
    PreparedStatement stmtPedido = null;
    PreparedStatement stmtDetalle = null;
    ResultSet rsUsuario = null;
    ResultSet rs = null;

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        conexion = DriverManager.getConnection("jdbc:mysql://localhost:3306/electroshop", "root", "");

        int usuarioId = 0;
        stmtUsuario = conexion.prepareStatement("SELECT id FROM usuarios WHERE nombre = ?");
        stmtUsuario.setString(1, nombreUsuario);
        rsUsuario = stmtUsuario.executeQuery();

        if (rsUsuario.next()) {
            usuarioId = rsUsuario.getInt("id");
        } else {
            throw new Exception("Usuario no encontrado.");
        }

        BigDecimal total = new BigDecimal("0");
        for (int i = 0; i < precios.length; i++) {
            BigDecimal precio = new BigDecimal(precios[i]);
            int cantidad = Integer.parseInt(cantidades[i]);
            total = total.add(precio.multiply(new BigDecimal(cantidad)));
        }

        stmtPedido = conexion.prepareStatement(
            "INSERT INTO pedidos (usuario_id, total, estado) VALUES (?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS
        );
        stmtPedido.setInt(1, usuarioId);
        stmtPedido.setBigDecimal(2, total);
        stmtPedido.setString(3, "Pendiente");
        stmtPedido.executeUpdate();

        rs = stmtPedido.getGeneratedKeys();
        if (rs.next()) {
            int pedidoId = rs.getInt(1);

            for (int i = 0; i < nombresProductos.length; i++) {
                String nombreProducto = nombresProductos[i];
                int cantidad = Integer.parseInt(cantidades[i]);
                BigDecimal precioUnitario = new BigDecimal(precios[i]);

                stmtDetalle = conexion.prepareStatement(
                    "INSERT INTO detalle_pedido (pedido_id, nombre_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)"
                );
                stmtDetalle.setInt(1, pedidoId);
                stmtDetalle.setString(2, nombreProducto);
                stmtDetalle.setInt(3, cantidad);
                stmtDetalle.setBigDecimal(4, precioUnitario);
                stmtDetalle.executeUpdate();
                stmtDetalle.close();
            }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Pedido guardado</title>
    <style>
        body {
            background-color: #d4edda;
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
        }
        .mensaje-container {
            background-color: #c3e6cb;
            color: #155724;
            border: 1px solid #155724;
            border-radius: 10px;
            padding: 30px;
            text-align: center;
            max-width: 600px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
        }
        .mensaje-container h2 {
            font-size: 24px;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-top: 0;
        }
        .mensaje-container h2::before {
            content: '✔';
            margin-right: 10px;
            color: green;
        }
        .mensaje-container a {
            display: inline-block;
            margin-top: 20px;
            text-decoration: none;
            color: #155724;
            font-weight: bold;
        }
        .mensaje-container a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>
    <div class="mensaje-container">
        <h2>Pedido guardado correctamente.</h2>
        <a href="perfil.jsp">Ver historial</a>
    </div>
</body>
</html>
<%
        } else {
            out.println("<p style='color:red;'>Error: No se pudo obtener el ID del pedido insertado.</p>");
        }

    } catch (Exception e) {
        out.println("<p style='color:red;'>Error al guardar el pedido: " + e.getMessage() + "</p>");
    } finally {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (rsUsuario != null) rsUsuario.close(); } catch (Exception e) {}
        try { if (stmtUsuario != null) stmtUsuario.close(); } catch (Exception e) {}
        try { if (stmtPedido != null) stmtPedido.close(); } catch (Exception e) {}
        try { if (conexion != null) conexion.close(); } catch (Exception e) {}
    }
%>
