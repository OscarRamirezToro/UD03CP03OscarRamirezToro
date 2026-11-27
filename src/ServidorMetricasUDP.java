import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {

    private static final int PUERTO = 7070;
    private static final int TAMANO_BUFFER = 1024;

    public static void main(String[] args) {
        System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            byte[] bufferRecepcion = new byte[TAMANO_BUFFER];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(bufferRecepcion, bufferRecepcion.length);
                socket.receive(peticion);

                String comandoRecibido = new String(
                        peticion.getData(),
                        0,
                        peticion.getLength(),
                        StandardCharsets.UTF_8
                ).trim();

                System.out.println("Petición de " + peticion.getAddress() + ":" + peticion.getPort()
                        + " -> " + comandoRecibido);

                String respuesta = procesarComando(comandoRecibido);
                byte[] datosRespuesta = respuesta.getBytes(StandardCharsets.UTF_8);

                DatagramPacket paqueteRespuesta = new DatagramPacket(
                        datosRespuesta,
                        datosRespuesta.length,
                        peticion.getAddress(),
                        peticion.getPort()
                );

                socket.send(paqueteRespuesta);
            }
        } catch (SocketException e) {
            System.err.println("Error al abrir o usar el socket UDP en el puerto " + PUERTO + ": " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error de entrada/salida en el servidor: " + e.getMessage());
        }
    }

    private static String procesarComando(String comando) {
        switch (comando.toUpperCase()) {
            case "TIME":
                return OffsetDateTime.now().toString();

            case "RAM":
                Runtime runtime = Runtime.getRuntime();
                long libreBytes = runtime.freeMemory();
                long totalBytes = runtime.totalMemory();
                long maxBytes = runtime.maxMemory();

                long libreMB = libreBytes / (1024 * 1024);
                long totalMB = totalBytes / (1024 * 1024);
                long maxMB = maxBytes / (1024 * 1024);

                return String.format(
                        "RAM Libre = %d MB (%d bytes); instalada = %d MB (%d bytes); maxima = %d MB (%d bytes)",
                        libreMB, libreBytes, totalMB, totalBytes, maxMB, maxBytes
                );

            case "PING":
                return "PONG";

            default:
                return "ERROR: COMANDO_DESCONOCIDO";
        }
    }
}