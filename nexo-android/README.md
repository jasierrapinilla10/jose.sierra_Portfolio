# Nexo — App de Reservas de Áreas Comunes

App Android para la gestión y reserva de áreas comunes en edificios residenciales (salón de fiestas, gimnasio, piscina, etc.), desarrollada como proyecto semestral para la materia de Desarrollo de Plataformas Móviles en UTP.

## Descripción

Nexo permite a los residentes de un edificio ver la disponibilidad de las áreas comunes en tiempo real y reservarlas, mientras que los administradores gestionan el estado de mantenimiento de las áreas y supervisan las reservas activas. El proyecto se enfocó en un flujo de datos en tiempo real usando Firebase, con roles diferenciados según el tipo de usuario.

## Funcionalidades principales

- Autenticación de usuarios (Firebase Auth)
- Dos roles: **Residente** y **Administrador**, cada uno con su propio flujo dentro de la app
- Reserva de áreas comunes con validación de disponibilidad en tiempo real
- Panel de administrador para gestionar el estado de mantenimiento de las áreas
- Listado y control de reservas activas
- Interfaz con tema personalizado en rojo oscuro y dorado

## Tecnologías

- **Kotlin**
- **Firebase Authentication** — manejo de sesiones y usuarios
- **Firebase Firestore** — base de datos en tiempo real
- **Android Studio / Gradle (Kotlin DSL)**

## Equipo

Proyecto desarrollado en conjunto con: Karla Colina, Jeesit Martinez, Andres Mendoza y Octavio Ramos.

## Estructura del proyecto

```
nexo-android/
├── app/
│   ├── src/main/       → código fuente principal (activities, lógica, layouts, recursos)
│   ├── src/test/       → pruebas unitarias
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

## Nota sobre configuración de Firebase

Por seguridad, el archivo `app/google-services.json` no se incluye en este repositorio (está en `.gitignore`). Para correr el proyecto localmente hace falta generar uno propio desde la consola de Firebase y colocarlo en `app/`.

## Documento del proyecto

El informe completo del proyecto (alcance, diseño y sustentación) está disponible en [`docs/Nexo - Informe del Proyecto.pdf`](./docs/Nexo%20-%20Informe%20del%20Proyecto.pdf).
