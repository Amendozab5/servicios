# Proyecto de Servicios Web

Este proyecto es una aplicación Spring Boot que expone una variedad de servicios, incluyendo un front-end web con Thymeleaf, APIs REST y un servicio web SOAP. También se integra con servicios externos como Firebase y Frankfurter.app.

## Features

- **Autenticación de Dos Factores (2FA) con Google y Facebook:** Inicio de sesión seguro a través de OAuth2 con proveedores populares.
- **API REST de Conversión de Moneda:** Endpoints para convertir monedas utilizando los servicios de Frankfurter.app.
- **Servicio Web SOAP para Cálculo de Impuestos:** Un servicio SOAP para calcular impuestos sobre un monto determinado.
- **Integración con Firebase Realtime Database:** Conectividad con Firebase para la gestión de datos en tiempo real.
- **API de Heroku:** Endpoints para interactuar con la API de Heroku y obtener información sobre la cuenta, aplicaciones, regiones, etc.
- **CRUD de Productos:** Operaciones de Crear, Leer, Actualizar y Eliminar para productos almacenados en Firebase.
- **Interfaz de Usuario con Thymeleaf:** Vistas de usuario para el inicio de sesión y la visualización de perfiles.

## Instalación y Configuración

Siga estos pasos para configurar y ejecutar el proyecto en su entorno local:

1. **Clonar el Repositorio:**
   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd <NOMBRE_DEL_DIRECTORIO>
   ```

2. **Configurar Variables de Entorno:**

El archivo `application.properties` requiere la configuración de varias variables de entorno para funcionar correctamente.

### OAuth2 (Google y Facebook)

- `GOOGLE_CLIENT_ID`: El ID de cliente de su aplicación de Google.
- `GOOGLE_CLIENT_SECRET`: El secreto de cliente de su aplicación de Google.
- `GOOGLE_REDIRECT_URI`: La URI de redirección autorizada en su aplicación de Google (por ejemplo, `http://localhost:8080/login/oauth2/code/google`).
- `FACEBOOK_CLIENT_ID`: El ID de cliente de su aplicación de Facebook.
- `FACEBOOK_CLIENT_SECRET`: El secreto de cliente de su aplicación de Facebook.

### Firebase

- `FIREBASE_KEY_PATH`: La ruta al archivo de credenciales de su cuenta de servicio de Firebase. El archivo debe estar ubicado en la carpeta `src/main/resources`. Puede descargar este archivo desde la configuración de su proyecto en la consola de Firebase.
- `FIREBASE_RTDB_BASE_URL`: La URL de su base de datos en tiempo real de Firebase.

### Heroku

- `HEROKU_API_TOKEN`: Su token de la API de Heroku.

3. **Ejecutar la Aplicación:**

Puede ejecutar la aplicación utilizando Maven:

```bash
mvn spring-boot:run
```

La aplicación estará disponible en:

```
http://localhost:8080
```

---

## Uso

A continuación se muestran ejemplos de cómo interactuar con los diferentes servicios de la aplicación:

### Interfaz Web

- **Inicio de Sesión:**  
  Abra su navegador y vaya a  
  ```
  http://localhost:8080/login
  ```

- **Perfil de Usuario:**  
  Después de iniciar sesión, será redirigido a  
  ```
  http://localhost:8080/me
  ```

---

### API REST

#### Conversión de Moneda

```bash
curl "http://localhost:8080/api/tipo-cambio?from=USD&to=EUR&amount=100"
```

#### CRUD de Productos

- **Crear:** `POST /api/firebase/productos`
- **Leer:** `GET /api/firebase/productos`
- **Actualizar:** `PUT /api/firebase/productos/{id}`
- **Eliminar:** `DELETE /api/firebase/productos/{id}`

---

### Servicio Web SOAP

- **WSDL:**  
  ```
  http://localhost:8080/ws/impuesto.wsdl
  ```

- **Ejemplo de Request (usando curl):**

```bash
curl --header "content-type: text/xml" -d @request.xml http://localhost:8080/ws
```

Donde `request.xml` contiene:

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:gs="http://uteq.com/servicios/impuesto">
   <soapenv:Header/>
   <soapenv:Body>
      <gs:CalcularImpuestoRequest>
         <gs:monto>100</gs:monto>
      </gs:CalcularImpuestoRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

---

## Exponer la Aplicación con ngrok (Opcional)

Para pruebas locales que requieran una URL pública (como los callbacks de OAuth2), puede usar `ngrok`.

1. **Descargar ngrok:**  
   Descargue e instale `ngrok` desde su sitio web oficial:  
   https://ngrok.com/download

2. **Autenticar ngrok:**  
   Conecte su cuenta ejecutando:

```bash
ngrok authtoken <YOUR_NGROK_AUTHTOKEN>
```

3. **Exponer el puerto de la aplicación:**

```bash
ngrok http 8080
```

Esto le proporcionará una URL pública (por ejemplo):

```
https://xxxx-xxxx-xxxx-xxxx.ngrok-free.app
```

4. **Actualizar las URIs de Redirección:**

Si está usando ngrok, deberá actualizar las URIs de redirección en las configuraciones de su aplicación de Google y Facebook (y en su archivo `application.properties` o variables de entorno) para que apunten a la URL generada por ngrok.

Ejemplo:

```
https://xxxx-xxxx-xxxx-xxxx.ngrok-free.app/login/oauth2/code/google
```

**Importante:** Cada vez que inicie ngrok, obtendrá una URL diferente.

---

## Contribuciones

Las contribuciones son bienvenidas. Si desea contribuir a este proyecto, siga estos pasos:

1. Haga un fork del repositorio.
2. Cree una nueva rama:
   ```bash
   git checkout -b feature/nueva-funcionalidad
   ```
3. Realice sus cambios y haga commit:
   ```bash
   git commit -am "Añadir nueva funcionalidad"
   ```
4. Haga push a la rama:
   ```bash
   git push origin feature/nueva-funcionalidad
   ```
5. Cree un nuevo Pull Request.
