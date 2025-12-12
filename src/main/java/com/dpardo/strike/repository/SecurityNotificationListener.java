package com.dpardo.strike.repository;

import com.dpardo.strike.domain.SessionService;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class SecurityNotificationListener implements Runnable {

    private final SessionService sessionService = new SessionService();
    private static final String URL = "jdbc:postgresql://localhost:5432/strike";
    private static final String USER = "dpardo";
    private static final String PASS = "dpardo23";

    @Override
    public void run() {
        System.out.println("👂 [SECURITY] Iniciando listener de notificaciones PostgreSQL...");

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement()) {

            // Escuchamos el canal
            stmt.execute("LISTEN security_channel");

            while (true) {
                // Casteamos a la interfaz específica de PostgresDriver
                PGConnection pgconn = conn.unwrap(PGConnection.class);

                // Esperar notificaciones (bloquea 10 segundos y vuelve a checkear)
                PGNotification[] notifications = pgconn.getNotifications(10000);

                if (notifications != null) {
                    for (PGNotification notification : notifications) {
                        String payload = notification.getParameter();
                        System.out.println("🔔 [SECURITY] Alerta recibida para UserID: " + payload);

                        try {
                            int userId = Integer.parseInt(payload);
                            // Acción inmediata: Actualizar Redis
                            sessionService.refreshSessionInBackground(userId);
                        } catch (NumberFormatException e) {
                            System.err.println("Error en payload de notificación: " + payload);
                        }
                    }
                }

                // Evitar timeout por inactividad
                Statement keepAlive = conn.createStatement();
                keepAlive.execute("SELECT 1");
                keepAlive.close();
            }

        } catch (Exception e) {
            System.err.println("❌ [SECURITY] El listener falló: " + e.getMessage());
            e.printStackTrace();
        }
    }
}