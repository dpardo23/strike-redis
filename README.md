# Strike · Redis + PostgreSQL

Aplicación de escritorio en **Java + JavaFX** para gestionar estadísticas de fútbol: países, ligas,
equipos, jugadores y partidos. Proyecto del **Taller de Base de Datos** de la Universidad Mayor de
San Simón (UMSS), semestre II/2025.

Strike se implementó cuatro veces: la misma aplicación sobre cuatro tecnologías de datos distintas.

| Repositorio | Tecnología de datos | Enfoque |
|---|---|---|
| [strike-postgresql](https://github.com/dpardo23/strike-postgresql) | PostgreSQL + JDBC | la lógica de negocio vive en funciones y procedimientos almacenados |
| [srtike-hibernate](https://github.com/dpardo23/srtike-hibernate) | PostgreSQL + Hibernate/JPA | mapeo objeto-relacional sobre el mismo esquema |
| [strike-neo4j](https://github.com/dpardo23/strike-neo4j) | Neo4j | el dominio como grafo, consultado en Cypher |
| **strike-redis** (este) | Redis + PostgreSQL | sesiones en caché que se refrescan con `LISTEN`/`NOTIFY` |

![Panel de administración de Strike](img.png)

## Dos bases, cada una para lo suyo

- **PostgreSQL** guarda los datos del dominio, igual que en
  [strike-postgresql](https://github.com/dpardo23/strike-postgresql).
- **Redis** guarda la sesión de cada usuario. Al iniciar sesión, la sesión se serializa a JSON
  (Gson) y se guarda en la clave `strike:session:<id de usuario>` con `SETEX` y una expiración
  de 3600 s. Las conexiones salen de un `JedisPool`.

## Sesiones que se actualizan solas

Un hilo aparte mantiene una conexión a PostgreSQL escuchando el canal `security_channel`
(`LISTEN`). Cuando la base emite un `NOTIFY` con el id de un usuario, la aplicación vuelve a
cargar la sesión de ese usuario en Redis. Así, un cambio hecho en la base se refleja en la
caché sin esperar a que venza la sesión.

## Estado

El último commit (`f7e9849`, 19/12/2025) quedó marcado como *posiblemente no funcional*.
La versión entregada es el commit `1a2bc71` («final», 11/12/2025).

## Tecnologías

Java 21 · JavaFX 21 · Redis (Jedis 5.1) · PostgreSQL (driver JDBC 42.7.3) · Gson · Maven

## Ejecución

1. Redis en `127.0.0.1:6379` y PostgreSQL con la base `strike`.
2. Configurar la conexión a PostgreSQL en
   `src/main/java/com/dpardo/strike/repository/DatabaseConnection.java` y en
   `SecurityNotificationListener.java`.
3. `./mvnw clean package` y luego `./install_strike.sh` para crear un acceso directo en el menú
   de aplicaciones (Linux).
