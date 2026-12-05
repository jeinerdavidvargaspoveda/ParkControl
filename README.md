# ParkControl

Sistema básico de gestión de parqueadero desarrollado con Java Swing (JFrame), NetBeans, Maven y PostgreSQL.

## Funcionalidades
- Inicio de sesión.
- Registro de entrada y salida de vehículos.
- Consulta de vehículos dentro del parqueadero.
- Cálculo básico del cobro por hora.
- **CRUD de vehículos:** crear, consultar, actualizar y eliminar.
- **CRUD de usuarios:** crear, consultar, actualizar y eliminar.
- **CRUD de tarifas:** crear, consultar, actualizar y eliminar (solo tarifas inactivas).

## Documentación
Consulta el archivo **README.txt** para encontrar la explicación completa del proyecto, sus módulos, estructura, requisitos, configuración de PostgreSQL, ejecución en NetBeans y publicación en GitHub.

## Acceso inicial
- Usuario: `admin`
- Contraseña: `admin123`

## Requisitos
- JDK 17 o superior.
- Apache NetBeans con soporte Maven.
- PostgreSQL.

## Importante
Antes de subir el proyecto a un repositorio público, revisa `src/main/java/com/parkcontrol/config/DBConnection.java` y no incluyas contraseñas reales.
