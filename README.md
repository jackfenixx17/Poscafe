# PosCafé

Sistema de punto de venta de escritorio para una cafetería desarrollado en **Java 17** con interfaz gráfica en **Java Swing**, gestión de dependencias en **Maven** y persistencia relacional en **MySQL 8.0** mediante **Docker Compose**.

## Integrantes (Equipo 7)

- Jesús Israel Catzim Tzuc
- Diego Isaiah Lizarraga Ramírez

## Funcionalidades implementadas

- **RF-01 — Inicio y cierre de sesión:** Autenticación de usuarios activos con contraseñas almacenadas mediante hash (`PBKDF2WithHmacSHA256` + salt aleatoria) y control de acceso por rol (`Administrador` y `Cajero`).
- **RF-02 — Gestión de usuarios:** Alta, búsqueda, edición, cambio de contraseña, baja lógica y reactivación de cuentas.
- **RF-03 — Gestión de categorías:** CRUD de categorías del menú con protección contra eliminación si existen productos asociados.
- **RF-04 — Gestión de productos:** Catálogo con precios, búsqueda, edición, baja lógica y reactivación.
- **RF-05 — Control de inventario:** Consulta de existencias con alertas de stock mínimo, movimientos transaccionales (`Entrada`, `Ajuste`, `Merma`) y descuento automático al confirmar ventas.
- **RF-06 — Punto de venta:** Carrito de orden con validación de stock vigente, cálculo de subtotales y total, selección de método de pago (`Efectivo`, `Tarjeta`, `Transferencia`) y registro transaccional.
- **RF-07 — Historial de ventas:** Consulta detallada de ventas realizadas (folio, fecha y hora, cajero, método de pago, productos vendidos y total).
- **RF-08 — Reportes básicos de ventas:** Resúmenes por periodo predefinido (hoy, última semana, último mes) o rango personalizado con total vendido, número de ventas, ticket promedio y productos más vendidos.

## Estructura del repositorio

- `db/`: Scripts SQL de inicialización (`01_estructura.sql` con 8 tablas y `02_datos_iniciales.sql` con catálogos base).
- `docker-compose.yml`: Configuración del contenedor `poscafe-mysql` (MySQL 8.0, puerto `3306` y *healthcheck*).
- `pom.xml`: Configuración de Maven (`<release>17</release>`, MySQL Connector/J y JUnit 5).
- `src/main/java/com/poscafe/`: Código fuente en arquitectura de 6 capas (`config`, `seguridad`, `modelo`, `dao`, `servicio`, `vista`) y punto de entrada `App.java`.
- `src/main/resources/db.properties`: Parámetros de conexión externa hacia MySQL.
- `src/test/java/com/poscafe/`: Dobles DAO en memoria y 30 pruebas unitarias automatizadas con JUnit 5.
- `manual_tecnico.txt`: Especificaciones técnicas y pasos detallados para levantar y ejecutar el sistema.

## Flujo de trabajo en Git

El proyecto sigue **GitHub Flow** desde `main`, con ramas `feature/` por módulo y tres ramas `refactor/` integradas mediante Pull Requests verificados con `mvn clean test`.

## Ejecución rápida

1. Levantar MySQL en Docker: `docker compose up -d`
2. Ejecutar pruebas unitarias: `mvn clean test`
3. Iniciar la aplicación: `mvn compile exec:java`

Consulta `manual_tecnico.txt` para requisitos detallados, variables de entorno y credenciales de prueba.