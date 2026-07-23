# ElectroShop

Sitio web de e-commerce de productos electrónicos (laptops, celulares, componentes de PC, accesorios), desarrollado para una materia de desarrollo web.

## Descripción

Aplicación web con catálogo de productos por categoría, fichas de producto, carrito de compras, formulario de compra, y registro/login de usuarios con persistencia en base de datos.

## Funcionalidades

- Catálogo de productos organizado por categorías (laptops, monitores, teclados, tablets, smartwatches, componentes, etc.)
- Fichas de producto individuales
- Carrito de compras y formulario de pago
- Registro, login y perfil de usuario
- Persistencia de usuarios y pedidos en MySQL

## Tecnologías

- HTML5, CSS3
- JSP (Java Server Pages)
- MySQL

## Estructura

```
electroshop-web/
├── Index.html                  → página principal
├── DescripcionDeProductos/     → fichas de producto por categoría
├── Img/                        → imágenes del catálogo
├── Css/                        → estilos
├── BD/electroshop.sql          → script de la base de datos
├── login_usuario.jsp
├── registrar_usuario.jsp
├── perfil.jsp
├── guardarPedido.jsp
└── carrito.html / pago.html
```

## Base de datos

El script para crear la base de datos está en [`BD/electroshop.sql`](./BD/electroshop.sql). La conexión JDBC en los archivos `.jsp` apunta a `localhost:3306` con el usuario `root` para desarrollo local; ajusta las credenciales según tu entorno antes de correrlo.

## Nota

Este proyecto incluía originalmente un video de demostración que se excluyó del repositorio por su peso (67MB). Si quieres, puedo ayudarte a subirlo a YouTube y linkearlo aquí.
