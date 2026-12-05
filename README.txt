PARKCONTROL - SISTEMA BASICO DE GESTION DE PARQUEADERO
======================================================

1. DESCRIPCION DEL PROYECTO
---------------------------
ParkControl es una aplicacion de escritorio academica para apoyar la administracion
basica de un parqueadero. Esta desarrollada en Java usando Swing (ventanas JFrame)
y utiliza PostgreSQL como sistema gestor de base de datos.

El objetivo es registrar los vehiculos, controlar sus ingresos y salidas, calcular
un cobro sencillo por tiempo de permanencia y administrar informacion basica desde
una interfaz grafica.

2. TECNOLOGIAS UTILIZADAS
-------------------------
- Java JDK 17 o superior: lenguaje de programacion.
- Apache NetBeans: entorno de desarrollo para abrir y ejecutar el proyecto.
- Java Swing / JFrame: construccion de ventanas, formularios, botones y tablas.
- PostgreSQL: almacenamiento persistente de la informacion.
- JDBC PostgreSQL: controlador que permite que Java se comunique con PostgreSQL.
- Maven: administracion del proyecto y descarga automatica de la dependencia JDBC.

3. FUNCIONALIDADES PRINCIPALES
------------------------------
A. Inicio de sesion
   Permite ingresar al sistema con un usuario registrado en la tabla usuarios.
   La version inicial incluye:
       Usuario: admin
       Contrasena: admin123

B. Registro de entrada
   Registra la placa, el tipo de vehiculo y la fecha/hora de ingreso. El sistema
   impide registrar una segunda entrada activa para la misma placa.

C. Consulta de vehiculos dentro del parqueadero
   Muestra los vehiculos que tienen un movimiento con estado EN PARQUEADERO.
   La tabla se puede actualizar para consultar los datos mas recientes.

D. Registro de salida y cobro
   Busca un ingreso activo por placa, calcula el tiempo transcurrido y registra
   la salida junto con el valor pagado. El calculo cobra como minimo una hora y
   redondea hacia arriba cada hora iniciada.

E. Administracion de tarifas
   Permite crear una tarifa nueva, consultar las existentes, actualizar su valor
   y eliminar tarifas inactivas. Solo debe existir una tarifa activa a la vez.

4. CRUD INCLUIDOS
-----------------
El proyecto contiene tres modulos CRUD completos. CRUD significa:
- Create (Crear): insertar un registro nuevo.
- Read (Consultar): mostrar los registros guardados.
- Update (Actualizar): modificar un registro existente.
- Delete (Eliminar): borrar un registro cuando las reglas lo permiten.

CRUD 1 - VEHICULOS
   Crear: registra placa, tipo de vehiculo, propietario y telefono.
   Consultar: muestra todos los vehiculos registrados.
   Actualizar: permite cambiar tipo, propietario y telefono. La placa identifica
               el registro y no se modifica desde esta pantalla.
   Eliminar: elimina el vehiculo seleccionado del catalogo.

CRUD 2 - USUARIOS
   Crear: registra nombre de usuario, nombre completo, contrasena y rol.
   Consultar: muestra el listado de usuarios.
   Actualizar: permite modificar usuario, nombre y rol. Si se deja vacia la
               nueva contrasena, se conserva la anterior.
   Eliminar: permite eliminar usuarios, excepto el usuario inicial admin.
   Las contrasenas se guardan como resumen SHA-256, no como texto visible.

CRUD 3 - TARIFAS
   Crear: registra una nueva tarifa y la deja activa; las anteriores se desactivan.
   Consultar: muestra todas las tarifas, su valor, estado y fecha de actualizacion.
   Actualizar: cambia el valor y permite activar o desactivar la tarifa.
   Eliminar: solo permite borrar tarifas inactivas. La tarifa activa se conserva.

5. ESTRUCTURA DE CARPETAS
-------------------------
ParkControl/
  pom.xml
      Configuracion Maven y dependencia del controlador PostgreSQL JDBC.

  database/
      01_create_database.sql: crea la base de datos parkcontrol.
      02_schema.sql: crea las tablas y agrega el usuario y tarifa inicial.

  src/main/java/com/parkcontrol/
      Main.java: punto de inicio de la aplicacion.

      config/
          DBConnection.java: configura y abre la conexion con PostgreSQL.

      dao/
          AuthDAO.java: valida las credenciales.
          ParkingDAO.java: registra entradas, salidas, consulta ocupacion y tarifa.
          VehicleDAO.java: operaciones CRUD de vehiculos.
          UserDAO.java: operaciones CRUD de usuarios.
          TariffDAO.java: operaciones CRUD de tarifas.

      ui/
          LoginFrame.java: ventana de inicio de sesion.
          MainFrame.java: menu principal.
          VehiclesDialog.java: consulta de vehiculos dentro del parqueadero.
          VehiclesCrudFrame.java: interfaz CRUD de vehiculos.
          UsersCrudFrame.java: interfaz CRUD de usuarios.
          TariffsCrudFrame.java: interfaz CRUD de tarifas.

      util/
          PasswordUtil.java: genera el SHA-256 de las contrasenas.

6. REQUISITOS PREVIOS
---------------------
- Tener instalado JDK 17 o superior.
- Tener instalado Apache NetBeans con soporte para Maven.
- Tener instalado PostgreSQL.
- Conocer el usuario y la contrasena configurados en PostgreSQL.

7. CONFIGURACION DE LA BASE DE DATOS
------------------------------------
PASO 1. Abrir pgAdmin y conectarse al servidor PostgreSQL.

PASO 2. Crear la base de datos:
   - Abrir Query Tool conectado a la base postgres.
   - Abrir y ejecutar el archivo database/01_create_database.sql.
   - Este archivo contiene CREATE DATABASE parkcontrol.

PASO 3. Crear las tablas:
   - En pgAdmin, seleccionar la base de datos parkcontrol.
   - Abrir Query Tool.
   - Ejecutar el archivo database/02_schema.sql completo.
   - Verificar que aparezcan las tablas usuarios, vehiculos, tarifas y movimientos.

8. CONFIGURAR LA CONEXION JAVA - POSTGRESQL
-------------------------------------------
Abrir este archivo:
   src/main/java/com/parkcontrol/config/DBConnection.java

Revisar las siguientes constantes:
   URL      = jdbc:postgresql://localhost:5432/parkcontrol
   USER     = postgres
   PASSWORD = TU_CLAVE_POSTGRES

Cambiar TU_CLAVE_POSTGRES por la contrasena real del usuario PostgreSQL.
Si el usuario de PostgreSQL no se llama postgres, modificar tambien USER.
No subir contrasenas reales a un repositorio publico de GitHub. Para una entrega
academica, se recomienda dejar una clave de ejemplo y configurar la real localmente.

9. ABRIR Y EJECUTAR EN NETBEANS
-------------------------------
1. Descomprimir la carpeta ParkControl.
2. Abrir Apache NetBeans.
3. Seleccionar File > Open Project.
4. Buscar y seleccionar la carpeta ParkControl, donde se encuentra pom.xml.
5. Esperar a que Maven descargue la dependencia PostgreSQL JDBC.
6. Confirmar que la base de datos y la conexion esten configuradas.
7. Abrir Main.java y ejecutar el proyecto.

10. ACCESO INICIAL
------------------
Usuario: admin
Contrasena: admin123

Se recomienda cambiar la contrasena inicial despues de ingresar por primera vez.

11. REGLA DE COBRO
-----------------
El sistema toma la tarifa por hora activa. El tiempo se calcula desde la fecha/hora
de entrada hasta el momento de registrar la salida. Se cobra minimo una hora y
las fracciones de hora se redondean hacia arriba.
Ejemplo ilustrativo: si la tarifa es $3.000 y el tiempo facturable es de 2 horas,
el valor calculado es $6.000.

12. SUBIR EL PROYECTO A GITHUB
------------------------------
1. Instalar GitHub Desktop desde https://desktop.github.com/
2. Iniciar sesion con la cuenta de GitHub.
3. Seleccionar File > Add Local Repository.
4. Elegir la carpeta ParkControl.
5. Si GitHub Desktop indica que aun no es un repositorio, elegir Create a repository.
6. Escribir el resumen del cambio, por ejemplo: "Version inicial de ParkControl".
7. Seleccionar Commit to main.
8. Pulsar Publish repository y elegir si sera publico o privado.
9. Confirmar con Publish repository.

Antes de publicar, verificar que DBConnection.java no contenga una contrasena real.

13. ALCANCE Y LIMITACIONES
--------------------------
Esta entrega es una version basica academica. Incluye tres CRUD (vehiculos,
usuarios y tarifas), ademas del flujo de entrada, consulta de ocupacion y salida.
No incluye facturacion electronica, impresion de recibos, pagos en linea, control
fisico de cupos, reservas, auditoria ni recuperacion de contrasenas.

La autenticacion inicial utiliza SHA-256 para mantener el ejemplo sencillo. Para
un sistema de produccion se recomienda BCrypt o Argon2, variables de entorno para
credenciales, validacion de permisos en cada operacion y pruebas adicionales.

14. AUTORIA Y PROPOSITO
-----------------------
Proyecto academico: ParkControl.
Proposito: practicar Java Swing, conexion JDBC, operaciones CRUD y persistencia
de informacion mediante PostgreSQL.
