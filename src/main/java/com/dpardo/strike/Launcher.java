package com.dpardo.strike;

// --- NUEVO IMPORT ---
import com.dpardo.strike.repository.SecurityNotificationListener;

/**
 * Clase de lanzamiento para el 'Fat JAR'.
 * Sirve como un punto de entrada que luego llama al main() de la aplicación JavaFX principal.
 * Esto es necesario para solucionar problemas de compatibilidad con JavaFX modular.
 */
public class Launcher {
    public static void main(String[] args) {

        // --- NUEVA LÓGICA: INICIO DEL LISTENER DE SEGURIDAD ---
        // Arrancamos el hilo que escucha las notificaciones de PostgreSQL en segundo plano
        Thread securityThread = new Thread(new SecurityNotificationListener());
        securityThread.setDaemon(true); // 'Daemon' asegura que el hilo se cierre cuando cierres la ventana principal
        securityThread.setName("Security-Listener-Thread");
        securityThread.start();
        System.out.println("✅ [Launcher] Listener de seguridad iniciado.");
        // ------------------------------------------------------

        MainApplication.main(args);
    }

}