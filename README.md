# PosCafe

Sistema de punto de venta de escritorio en Java conectado a MySQL para una cafeteria.

## Integrantes

- Jesús Israel Catzim Tzuc
- Lizarraga Ramírez Diego Isaiah 
- Montañez Lugo Darset Isabel


## Estructura del repositorio
- `db/`: Scripts SQL (`01_estructura.sql` y `02_datos_iniciales.sql`).
- `docker-compose.yml`: Configuracion del contenedor MySQL 8.0.
- `pom.xml`: Configuracion de Maven (Java 17, conector MySQL JDBC y JUnit 5).
- `src/main/java/com/poscafe/`: Codigo fuente separado en paquetes (`config`, `seguridad`, `modelo`, `dao`, `servicio`, `vista`).
- `src/main/resources/db.properties`: Parametros de conexion a la base de datos.
- `src/test/java/com/poscafe/`: Pruebas unitarias en JUnit 5.
- `manual_tecnico.txt`: Especificaciones tecnicas y pasos para levantar y ejecutar el sistema.