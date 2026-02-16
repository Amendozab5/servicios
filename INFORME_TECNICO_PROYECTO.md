# 0. Portada

**INFORME TÉCNICO DE ANÁLISIS DE PROYECTO DE INTEGRACIÓN DE SERVICIOS**

---

- **Título del Proyecto:** `servicios` - API de Orquestación y Consumo de Servicios Externos
- **Autor:** Angello Mendoza (Estudiante)
- **Auditor/Redactor:** Asistente de IA (Senior Technical Writer)
- **Fecha de Emisión:** 14 de febrero de 2026
- **Asignatura:** Taller de Integración de Sistemas / Desarrollo de Software (Sugerido)
- **Repositorio:** No especificado

---

# 1. Resumen Ejecutivo

El presente informe detalla el análisis técnico del proyecto `servicios`, una aplicación backend desarrollada sobre el framework Spring Boot. El sistema se especializa en la orquestación y consumo de múltiples APIs externas, demostrando una alta capacidad de interoperabilidad. Las funcionalidades clave implementadas incluyen la autenticación de usuarios mediante los protocolos OAuth2 de Google y Facebook, la gestión de datos en una base de datos NoSQL a través del SDK de Firebase, el consumo de un servicio REST de terceros para conversión de moneda (Frankfurter API) y la consulta de metadatos de despliegue desde la Platform API de Heroku. Adicionalmente, el proyecto expone un servicio web basado en SOAP. Este documento evalúa la arquitectura de software, las implementaciones, las prácticas de seguridad y las pruebas funcionales, concluyendo con una serie de recomendaciones técnicas para la mejora continua del proyecto.

# 2. Alcance y Objetivos de la Práctica

El objetivo principal de este proyecto es el diseño, desarrollo y validación de una aplicación backend robusta que sirva como punto central para la integración con un ecosistema heterogéneo de servicios web.

Los objetivos específicos alcanzados son:
- **Implementar un sistema de autenticación federada**, delegando la gestión de identidades a proveedores de confianza como Google y Facebook mediante el protocolo OAuth2.
- **Demostrar la capacidad de consumir y operar sobre una base de datos como servicio (DBaaS)**, en este caso, Firebase Realtime Database, a través de su SDK oficial.
- **Integrar APIs REST de terceros** para enriquecer la funcionalidad de la aplicación, como se evidencia con el consumo de la API de Frankfurter para tasas de cambio.
- **Interactuar con una Plataforma como Servicio (PaaS) a nivel de API**, consultando la metadata de despliegue de Heroku para simular procesos de CI/CD y gestión de infraestructura.
- **Exponer servicios propios con diferentes protocolos**, incluyendo una API RESTful moderna y un servicio web SOAP, demostrando flexibilidad en la arquitectura de servicios.

# 3. Integración de APIs Externas

Esta sección constituye el núcleo del análisis, detallando cada una de las integraciones con servicios externos, la configuración requerida y la evidencia de su funcionamiento. Se adjunta diagrama de arquitectura del sistema por separado para ilustrar las interacciones a alto nivel.

## 3.1 Google OAuth

### Descripción del Flujo
El sistema utiliza el `spring-boot-starter-oauth2-client` para implementar el flujo de "Authorization Code Grant". Al acceder a una ruta protegida, el usuario es redirigido a la página de consentimiento de Google. Tras una autenticación exitosa, Google invoca un endpoint de callback (`/login/oauth2/code/google`) gestionado por Spring Security, que intercambia el código de autorización por un token de acceso y obtiene los datos del perfil del usuario.

### Endpoints Internos Implicados
- `/oauth2/authorization/google`: Endpoint de Spring Security que inicia el flujo de autenticación.
- `/login/oauth2/code/google`: Endpoint de callback gestionado por Spring Security.
- `/me`: Endpoint personalizado en `HomeController.java` que muestra los datos del usuario autenticado.

### Configuración Requerida
La configuración se centraliza en el archivo `application.properties` y es fundamental para el funcionamiento del flujo. Incluye las credenciales del cliente OAuth2 y, **críticamente para entornos con proxy como Ngrok**, configuraciones para el manejo de cabeceras reenviadas y la gestión de cookies de sesión.

```properties
# /src/main/resources/application.properties

# =========================
# CONFIGURACIÓN PARA PROXY (Ej: Ngrok)
# =========================
# Estrategia para confiar en las cabeceras reenviadas por el proxy.
# Esencial para que la aplicación construya URLs con el protocolo (HTTPS) y host correctos.
server.forward-headers-strategy=framework
# Nombres de las cabeceras que el proxy utiliza para la IP original y el protocolo.
server.tomcat.remoteip.protocol-header=x-forwarded-proto
server.tomcat.remoteip.remote-ip-header=x-forwarded-for

# Configuración de la cookie de sesión. Esencial para mantener la sesión
# (y el estado de OAuth2) a través de redirecciones cross-site y HTTPS.
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.same-site=none

# =========================
# GOOGLE OAUTH2
# =========================
spring.security.oauth2.client.registration.google.client-id=...
spring.security.oauth2.client.registration.google.client-secret=...
spring.security.oauth2.client.registration.google.scope=openid,profile,email
# URI de redirección explícita para asegurar la URL correcta detrás del proxy.
# Ejemplo: https://<ID-DE-NGROK>.ngrok-free.app/login/oauth2/code/google
spring.security.oauth2.client.registration.google.redirect-uri=https://<ID-DE-NGROK>.ngrok-free.app/login/oauth2/code/google
```

La configuración adicional para `server.*` es crucial cuando la aplicación se ejecuta detrás de un proxy inverso (como Ngrok) que maneja el tráfico HTTPS. Estas propiedades le indican a Spring Boot que confíe en las cabeceras `X-Forwarded-*` para construir las URLs de redirección con el protocolo (`https`) y el host correctos, y aseguran que la cookie de sesión se maneje adecuadamente en un contexto seguro y entre diferentes sitios, evitando errores como `redirect_uri_mismatch` y `[authorization_request_not_found]`.

### Evidencia
[AQUÍ IRÍA UNA IMAGEN: Página de consentimiento de Google solicitando permisos | INSERTAR EN: 3.1 Evidencia | FUENTE: Navegador Web]
[AQUÍ IRÍA UNA IMAGEN: Vista HTML de la página de perfil /me tras login con Google | INSERTAR EN: 3.1 Evidencia | FUENTE: Navegador Web]

### Riesgos y Mitigaciones
- **Riesgo:** Exposición del `client-secret` en el control de versiones.
- **Mitigación Sugerida:** Externalizar los secretos a variables de entorno o un servicio de gestión de secretos (ver sección 6).

## 3.2 Facebook Login / API

### Descripción del Flujo
El flujo es análogo al de Google, utilizando el mismo estándar OAuth2 y el "Authorization Code Grant". La configuración en Spring Security define los endpoints específicos de Facebook para la autorización, obtención de tokens y consulta de información del usuario.

### Endpoints Internos Implicados
- `/oauth2/authorization/facebook`: Endpoint que inicia el flujo.
- `/login/oauth2/code/facebook`: Endpoint de callback gestionado por Spring Security.
- `/me`: Mismo endpoint que en el caso de Google, demostrando la abstracción proporcionada por Spring Security sobre el `OAuth2User`.

### Configuración Requerida
La configuración en `application.properties` especifica los URIs de la plataforma de Facebook y las credenciales de la aplicación.

```properties
# /src/main/resources/application.properties

# =========================
# FACEBOOK OAUTH2
# =========================
spring.security.oauth2.client.registration.facebook.client-id=...
spring.security.oauth2.client.registration.facebook.client-secret=...
spring.security.oauth2.client.registration.facebook.scope=email,public_profile

spring.security.oauth2.client.provider.facebook.authorization-uri=...
spring.security.oauth2.client.provider.facebook.token-uri=...
spring.security.oauth2.client.provider.facebook.user-info-uri=...
spring.security.oauth2.client.provider.facebook.user-name-attribute=id
```

### Evidencia
[AQUÍ IRÍA UNA IMAGEN: Página de login de Facebook y solicitud de permisos | INSERTAR EN: 3.2 Evidencia | FUENTE: Navegador Web]
[AQUÍ IRÍA UNA IMAGEN: Vista HTML de la página de perfil /me tras login con Facebook | INSERTAR EN: 3.2 Evidencia | FUENTE: Navegador Web]

## 3.3 Firebase
El proyecto se integra con Firebase Realtime Database no a través de llamadas REST manuales, sino utilizando el **SDK oficial de Firebase Admin para Java** (`com.google.firebase:firebase-admin`), lo cual es la práctica recomendada para entornos de backend. El SDK gestiona la comunicación y autenticación de forma transparente.

### Configuración y Autenticación
La autenticación del backend contra los servicios de Firebase se realiza mediante una **Cuenta de Servicio (Service Account)**. Este es un tipo especial de cuenta no humana de Google, diseñada para que las aplicaciones se autentiquen y realicen llamadas autorizadas a las APIs de Google. El archivo `firebase-service-account.json` es la clave privada de esta cuenta. Contiene credenciales criptográficas que permiten al SDK de Firebase Admin firmar las solicitudes, probando así la identidad de la aplicación de forma segura sin necesidad de intervención humana. La configuración en `FirebaseConfig.java` lee la ruta a este archivo JSON y la URL de la base de datos desde `application.properties` para inicializar la conexión.

### Modelo/DTO y Endpoints
Se ha implementado una API RESTful completa para la entidad `Producto.java`, expuesta a través de `ProductoController.java`.

- **Base URL:** `/api/firebase/productos`
- **Endpoints:** `POST /`, `GET /`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`
- **Modelo:** `com.uteq.servicios.model.Producto`

### Ejemplos de Request/Response
- **Request `POST /api/firebase/productos`:**
  ```json
  {
      "nombre": "RTX 5090",
      "precio": 99.99
  }
  ```
- **Response `201 Created`:**
  ```json
  {
      "id": "-OlSJIXo1mTpMNEslsV5",
      "nombre": "RTX 5090",
      "precio": 99.99
  }
  ```

### Evidencia
[AQUÍ IRÍA UNA IMAGEN: Respuesta 201 Created al crear un producto en Firebase | INSERTAR EN: 3.3 Evidencia | FUENTE: Postman]
[AQUÍ IRÍA UNA IMAGEN: Vista de la base de datos en la consola de Firebase mostrando el nuevo producto | INSERTAR EN: 3.3 Evidencia | FUENTE: Consola de Firebase]

## 3.4 Heroku Platform API (Consulta de Despliegue)
Para simular un proceso de gestión de despliegue, el sistema consume la Platform API de Heroku. Se utiliza `WebClient` del módulo `spring-boot-starter-webflux`, demostrando la capacidad de realizar llamadas HTTP reactivas y no bloqueantes.

### Token y Headers
La autenticación se realiza mediante un token de portador (Bearer Token). El `HerokuService.java` construye las peticiones con las siguientes cabeceras HTTP, como requiere la API:
- `Authorization`: `Bearer <token>`
- `Accept`: `application/vnd.heroku+json; version=3`

### Endpoints Consultados
El `HerokuService.java` implementa métodos para consultar los siguientes endpoints de la API de Heroku:
- `GET /account`
- `GET /apps`
- `GET /regions`
- `GET /dyno-sizes`

### Justificación de "Simulación de Despliegue"
Dado que la cuenta de Heroku utilizada no dispone de un método de pago, no es posible crear o gestionar aplicaciones. La funcionalidad implementada consiste en una **simulación de un panel de despliegue**, consultando metadatos estáticos y de la cuenta. Esto se evidencia en el endpoint `GET /api/heroku/deployment-summary`, que agrega los resultados de las llamadas anteriores y añade una nota explicativa.

### Evidencia
[AQUÍ IRÍA UNA IMAGEN: Respuesta JSON del endpoint /api/heroku/deployment-summary | INSERTAR EN: 3.4 Evidencia | FUENTE: Postman o Navegador Web]

# 4. Código Comentado y Explicación Técnica

## Estructura de Paquetes
- `com.uteq.servicios.config`: Clases de configuración para Beans, Seguridad y propiedades de la aplicación (`@Configuration`, `@ConfigurationProperties`).
- `com.uteq.servicios.controller`: Controladores REST que exponen los endpoints de la aplicación (`@RestController`).
- `com.uteq.servicios.service`: Clases de servicio que encapsulan la lógica de negocio (`@Service`).
- `com.uteq.servicios.model`: Entidades de dominio o Plain Old Java Objects (POJOs).
- `com.uteq.servicios.dto`: Data Transfer Objects para la validación y transferencia de datos.
- `com.uteq.servicios.external`: Clientes para APIs de terceros (aunque `HerokuService` y `FirebaseService` también cumplen esta función).
- `com.uteq.servicios.soap`: Clases relacionadas con el endpoint SOAP.

## Fragmentos de Código Relevantes

### `pom.xml`: Dependencias Clave
```xml
<!-- /pom.xml -->

<!-- Soporte para Web MVC, REST Controllers -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- Cliente HTTP reactivo (usado para Heroku) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>

<!-- Seguridad, incluyendo OAuth2 Client -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<!-- SDK de Firebase Admin -->
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.2.0</version>
</dependency>

<!-- Procesador para generar metadatos de configuración -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-configuration-processor</artifactId>
    <optional>true</optional>
</dependency>
```

### `HerokuService.java`: Uso de WebClient y `HerokuProperties`
```java
// /src/main/java/com/uteq/servicios/service/HerokuService.java

@Service
public class HerokuService {

    private final WebClient client;

    // Inyecta la clase de propiedades en lugar de @Value, para una mejor organización.
    public HerokuService(HerokuProperties herokuProperties) {
        this.client = WebClient.builder()
                .baseUrl(herokuProperties.getBase())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + herokuProperties.getToken())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.heroku+json; version=3")
                .build();
    }

    // Realiza una llamada GET no bloqueante y espera el resultado.
    public Object getAccount() {
        return client.get().uri("/account")
                .retrieve()
                .bodyToMono(Object.class)
                .block(); // .block() es usado por simplicidad, en un entorno reactivo puro se devolvería el Mono.
    }

    // Agrega los resultados de varias llamadas en un solo mapa.
    public Map<String, Object> deploymentSummary() {
        Object account = getAccount();
        Object apps = listApps();
        // ... más llamadas
        return Map.of(
                "account", account,
                "apps", apps,
                // ... más datos
                "note", "No se crean apps reales porque Heroku requiere método de pago..."
        );
    }
}
```

### `SecurityConfig.java`: Autenticación Federada con OAuth2
```java
// /src/main/java/com/uteq/servicios/config/SecurityConfig.java

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // Se deshabilita la protección CSRF, común para APIs RESTful sin estado.
            .csrf(csrf -> csrf.disable())
            // Se define la autorización para las peticiones HTTP.
            .authorizeHttpRequests(auth -> auth
                // Las rutas bajo /api/, /ws/ y /actuator/ son públicas y no requieren autenticación.
                .requestMatchers("/api/**", "/ws/**", "/actuator/**").permitAll()
                // Cualquier otra petición debe ser autenticada.
                .anyRequest().authenticated()
            )
            // Se habilita el login con OAuth2 con la configuración por defecto.
            .oauth2Login(oauth -> oauth
                // Tras un login exitoso, se redirige al usuario a /me.
                .defaultSuccessUrl("/me", true)
            )
            // Se configura el proceso de logout.
            .logout(logout -> logout
                // Tras cerrar sesión, se redirige a la raíz (/) y se permite el acceso a todos.
                .logoutSuccessUrl("/").permitAll()
            );

        return http.build();
    }
}
```

# 5. Pruebas y Evidencias

A continuación, se presenta una tabla con los principales endpoints implementados y su descripción.

| Método | Ruta                               | Descripción                                                          | Status OK |
|--------|------------------------------------|----------------------------------------------------------------------|-----------|
| GET    | `/login`                           | Muestra la página de inicio de sesión personalizada con opciones OAuth2. | 200       |
| GET    | `/me`                              | Muestra una página de perfil HTML con los datos del usuario.         | 200       |
| GET    | `/api/tipo-cambio`                 | Convierte una cantidad entre dos monedas.                            | 200       |
| POST   | `/api/firebase/productos`          | Crea un nuevo producto en Firebase.                       | 201       |
| GET    | `/api/firebase/productos`          | Lista todos los productos de Firebase.                    | 200       |
| GET    | `/api/heroku/deployment-summary`   | Devuelve un resumen de la metadata de despliegue de Heroku.| 200       |
| POST   | `/ws` (SOAP)                       | Endpoint para el servicio de cálculo de impuestos.        | 200       |

[AQUÍ IRÍA UNA IMAGEN: Tabla de resultados de una colección de Postman mostrando todos los endpoints con status 200/201 OK | INSERTAR EN: 5. Pruebas y evidencias | FUENTE: Postman]

# 6. Seguridad y Buenas Prácticas

## Manejo de Secretos
- **Observación:** Las credenciales sensibles (`client-secret` de Google/Facebook, `token` de Heroku, etc.) están hardcodeadas en `application.properties`. Esto representa un **riesgo de seguridad crítico**, ya que cualquiera con acceso al repositorio de código puede obtenerlas.
- **Recomendación:** **Externalizar todos los secretos**. Utilizar variables de entorno del sistema operativo donde se despliega la aplicación. Spring Boot las leerá automáticamente. Por ejemplo, `spring.security.oauth2.client.registration.google.client-secret` puede ser seteado por una variable de entorno `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_SECRET`.

## CSRF y CORS
- **CSRF:** La protección contra Cross-Site Request Forgery está **deshabilitada** en `SecurityConfig.java` (`csrf -> csrf.disable()`). Esto es común y aceptable para APIs RESTful que no dependen de sesiones basadas en cookies y son consumidas por clientes que envían tokens (como un frontend en React/Angular con tokens JWT/OAuth). Sin embargo, si la aplicación fuera a ser consumida directamente desde un navegador con formularios tradicionales, esto sería un riesgo.
- **CORS:** No se ha definido una configuración explícita para Cross-Origin Resource Sharing. Si un frontend alojado en un dominio diferente (ej. `www.mi-frontend.com`) intenta llamar a esta API (ej. `localhost:8080`), los navegadores bloquearán las peticiones por la política de Same-Origin.
- **Recomendación:** Añadir una configuración de CORS en `SecurityConfig.java` si se prevé un consumo desde un frontend en otro dominio, especificando los orígenes permitidos.

## Logs
- **Observación:** Se ha implementado un sistema de logging robusto (SLF4J) que fue útil para depurar problemas de conexión.
- **Recomendación:** Asegurarse de que en un entorno de producción el nivel de log no sea tan verboso como `DEBUG` o `INFO` para todas las clases, y nunca registrar en los logs información sensible como tokens, contraseñas o datos personales.

# 7. Reflexión Final: Interoperabilidad y Reutilización de Servicios

La ejecución de este proyecto ha puesto de manifiesto la potencia y flexibilidad del ecosistema de Spring para actuar como un concentrador de servicios. La interoperabilidad, es decir, la capacidad de sistemas heterogéneos para comunicarse, ha sido el pilar de esta práctica. Hemos integrado con éxito servicios que operan sobre diferentes paradigmas y protocolos: la autenticación delegada de OAuth2, la manipulación de datos en tiempo real mediante el SDK de Firebase que abstrae su protocolo subyacente, y el consumo de APIs RESTful estándar como Frankfurter y Heroku. El framework maneja de forma elegante las complejidades de cada integración, permitiendo al desarrollador centrarse en la lógica de negocio. Por ejemplo, la clase `WebClient` facilitó enormemente la construcción y ejecución de llamadas HTTP reactivas a la API de Heroku, gestionando la construcción de cabeceras y la deserialización de respuestas de forma fluida.

La reutilización de servicios y componentes es otra lección fundamental extraída. La arquitectura del proyecto, separada en capas (`controller`, `service`, `config`), promueve un código más limpio y mantenible. La creación de clases `@ConfigurationProperties` como `FirebaseProperties` y `HerokuProperties` es un claro ejemplo de reutilización y buenas prácticas; en lugar de dispersar la configuración con anotaciones `@Value` por todo el código, se centraliza en un único objeto inyectable, facilitando futuras modificaciones y pruebas. De igual manera, la capa de servicio (`HerokuService`, `FirebaseService`) encapsula toda la lógica de comunicación con las APIs externas. Esto significa que los controladores son simples y su única responsabilidad es exponer los datos, sin conocer los detalles de cómo se obtienen. Si mañana la API de Heroku cambiara o quisiéramos añadir caching, solo tendríamos que modificar el `HerokuService`, sin tocar el `HerokuController`.

La principal ventaja de este enfoque es la modularidad y la escalabilidad. Añadir una nueva integración (por ejemplo, una API de pagos) seguiría el mismo patrón: crear una clase de propiedades, un servicio que consuma la API y un controlador que la exponga, sin afectar al resto de la aplicación. Sin embargo, el proyecto presenta limitaciones inherentes a su estado actual. La más notoria es la gestión de secretos hardcodeados, una práctica inaceptable en producción. Además, el almacenamiento de usuarios en memoria (`UsuarioService`) lo hace no persistente. La solución ideal sería migrar también esta gestión a una base de datos, posiblemente la misma instancia de Firebase, creando una nueva colección para los usuarios de la aplicación. Estos puntos no son fallos, sino oportunidades de aprendizaje y futuras iteraciones que reflejan el ciclo de vida real del desarrollo de software.

# 8. Anexos

## 8.1 Lista de Capturas Sugeridas
1.  Página de consentimiento de Google solicitando permisos (Sección 3.1)
2.  Respuesta JSON del endpoint `/me` tras login con Google (Sección 3.1)
3.  Página de login de Facebook y solicitud de permisos (Sección 3.2)
4.  Respuesta JSON del endpoint `/me` tras login con Facebook (Sección 3.2)
5.  Respuesta 201 Created al crear un producto en Firebase (Sección 3.3)
6.  Vista de la base de datos en la consola de Firebase mostrando el nuevo producto (Sección 3.3)
7.  Respuesta JSON del endpoint `/api/heroku/deployment-summary` (Sección 3.4)
8.  Tabla de resultados de una colección de Postman mostrando todos los endpoints con status 200/201 OK (Sección 5)

## 8.2 Lista de Archivos Clave Revisados
- `C:\Users\aamen\Desktop\servicios\pom.xml`
- `C:\Users\aamen\Desktop\servicios\src\mainesources\application.properties`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\config\SecurityConfig.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\config\FirebaseConfig.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\config\FirebaseProperties.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\config\HerokuProperties.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\controller\HomeController.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\controller\ProductoController.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\controller\HerokuController.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\service\FirebaseService.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\service\HerokuService.java`
- `C:\Users\aamen\Desktop\servicios\src\main\java\com\uteq\servicios\model\Producto.java`

## 8.3 Variables de Entorno Esperadas
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_ID`
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_GOOGLE_CLIENT_SECRET`
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_FACEBOOK_CLIENT_ID`
- `SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_FACEBOOK_CLIENT_SECRET`
- `FIREBASE_KEY_PATH`
- `FIREBASE_RTDB_BASE_URL`
- `HEROKU_API_BASE`
- `HEROKU_API_TOKEN`

```
