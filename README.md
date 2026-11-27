# Servidor y Cliente UDP de Métricas de Sistema y Tiempo

Aplicación cliente-servidor desarrollada en Java utilizando sockets no orientados a conexión (**UDP**) mediante las clases `DatagramSocket` y `DatagramPacket`. El servidor escucha de forma indefinida en el puerto `7070` y responde con métricas de tiempo y memoria JVM a las peticiones recibidas.

---

## 1. Arquitectura y Componentes

El proyecto consta de dos clases principales independientes:

* **`ServidorMetricasUDP.java`**: Servicio iterativo que abre un `DatagramSocket` en el puerto `7070`. Permanece en bucle infinito esperando datagramas entrantes, extrae el payload en codificación `UTF-8`, procesa el comando recibido y devuelve la respuesta a la dirección IP y puerto de origen del remitente (`peticion.getAddress()` y `peticion.getPort()`).
* **`ClienteMetricasUDP.java`**: Aplicación de consola interactiva que envía comandos al servidor (`127.0.0.1:7070`) y espera la respuesta con un tiempo límite máximo de **3 segundos** (`setSoTimeout(3000)`).

---

## 2. Protocolo de Comunicación

* **Protocolo de transporte:** UDP (User Datagram Protocol).
* **Dirección y puerto por defecto:** `127.0.0.1:7070`.
* **Codificación de caracteres:** `UTF-8`.
* **Tamaño máximo de datagrama (buffer):** `1024` bytes.
* **Sensibilidad a mayúsculas:** El servidor normaliza los comandos recibidos a mayúsculas (`.toUpperCase()`), por lo que admite tanto `TIME` como `time` o `Time`.

### Especificación de Comandos y Respuestas

| Comando | Descripción | Formato exacto de respuesta | Ejemplo de salida |
| :--- | :--- | :--- | :--- |
| `TIME` | Solicita la fecha y hora actual del servidor. | Estándar **ISO-8601** con desplazamiento horario (`OffsetDateTime.now()`). | `2026-11-27T14:05:12.341+01:00` |
| `RAM` | Solicita el estado de la memoria de la JVM mediante `Runtime.getRuntime()`. | Tres campos separados por punto y coma (`;`), indicando cada métrica en **MB** y su valor exacto en **bytes** entre paréntesis:<br>`RAM Libre = <X> MB (<bytes> bytes); instalada = <Y> MB (<bytes> bytes); maxima = <Z> MB (<bytes> bytes)` | `RAM Libre = 26 MB (27580200 bytes); instalada = 30 MB (31457280 bytes); maxima = 4096 MB (4294967296 bytes)` |
| `PING` | Comprobación básica de conectividad con el servidor. | Cadena literal `PONG`. | `PONG` |
| `SALIR` | Finaliza la ejecución del cliente. | *Comando local*: no se envía ningún datagrama al servidor; cierra el flujo de entrada, libera el socket y termina el programa. | *(Cierre de consola)* |
| *Otro* | Cualquier cadena distinta a los comandos anteriores. | Mensaje estandarizado de error. | `ERROR: COMANDO_DESCONOCIDO` |

---

## 3. Gestión de Errores y Cierre de Recursos

### Control de Timeout en el Cliente
Al tratarse de UDP (protocolo sin confirmación de entrega), el cliente configura un tiempo máximo de espera de **3000 ms** mediante `socket.setSoTimeout(3000)`. Si el servidor está apagado o el paquete se pierde en la red y vence el temporizador, se captura la excepción `SocketTimeoutException` mostrando el siguiente mensaje sin interrumpir la ejecución del cliente:

```text
Error: Paquete UDP perdido o servidor inalcanzable
```

### Validación de Comandos
El cliente incluye el conjunto `COMANDOS_VALIDOS` (`TIME`, `RAM`, `PING`) para validar las entradas del usuario. En la configuración actual, permite el envío de comandos no reconocidos para verificar la respuesta de error del servidor (`ERROR: COMANDO_DESCONOCIDO`), aunque dispone de la validación previa lista para restringir el tráfico antes de enviar el datagrama.

### Liberación de Sockets
Tanto el `DatagramSocket` del servidor como el `DatagramSocket` y el `Scanner` del cliente están encapsulados en bloques **`try-with-resources`**, garantizando el cierre automático de los sockets y la liberación del puerto `7070` al finalizar o ante cualquier excepción de entrada/salida (`IOException`).

---

## 4. Instrucciones de Compilación y Ejecución

1. **Compilar ambas clases** desde la terminal en la carpeta de código fuente:
   ```bash
   javac ServidorMetricasUDP.java ClienteMetricasUDP.java
   ```

2. **Iniciar primero el servidor** en una terminal:
   ```bash
   java ServidorMetricasUDP
   ```

3. **Ejecutar el cliente** en una segunda terminal:
   ```bash
   java ClienteMetricasUDP
   ```

---

## 5. Ejemplo de Ejecución

### Salida del Servidor
```text
Servidor UDP de métricas escuchando en el puerto 7070
Petición de /127.0.0.1:56290 -> HOLA
Petición de /127.0.0.1:56290 -> TIME
Petición de /127.0.0.1:56290 -> RAM
Petición de /127.0.0.1:56290 -> PING
Petición de /127.0.0.1:56290 -> PONG
```

### Salida del Cliente
```text
Cliente UDP de métricas. Servidor: 127.0.0.1:7070
Comandos: TIME, RAM, PING, SALIR
Comando> hola
Respuesta: ERROR: COMANDO_DESCONOCIDO
Comando> Time
Respuesta: 2026-11-27T14:05:12.341+01:00
Comando> RAM
Respuesta: RAM Libre = 26 MB (27580200 bytes); instalada = 30 MB (31457280 bytes); maxima = 4096 MB (4294967296 bytes)
Comando> PING
Respuesta: PONG
Comando> PONG
Respuesta: ERROR: COMANDO_DESCONOCIDO
Comando> salir
```