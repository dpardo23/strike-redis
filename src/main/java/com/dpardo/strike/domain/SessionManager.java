package com.dpardo.strike.domain;

import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor global de la sesión.
 * Soporta SessionInfo (Legacy) y AppSession (Reactiva con Redis).
 */
public final class SessionManager {

    private static SessionInfo currentSessionInfo; // Información básica (BD)
    private static AppSession currentAppSession;   // Información rica (Redis)

    // Lista de oyentes (Controllers) suscritos a cambios de seguridad
    private static final List<Runnable> listeners = new ArrayList<>();

    private SessionManager() {}

    // --- Métodos Legacy (BD) ---
    public static void setCurrentSession(SessionInfo sessionInfo) {
        currentSessionInfo = sessionInfo;
    }

    public static SessionInfo getCurrentSession() {
        return currentSessionInfo;
    }

    /**
     * Obtiene el ID de usuario de la sesión legacy (usado por DatabaseConnection).
     */
    public static Integer getCurrentUserId() {
        return currentSessionInfo != null ? currentSessionInfo.userId() : null;
    }

    // --- Métodos Reactivos (Redis/AppSession) ---

    /**
     * Guarda la sesión enriquecida y notifica a toda la UI que hubo cambios.
     */
    public static void setAppSession(AppSession appSession) {
        currentAppSession = appSession;
        notifyListeners();
    }

    public static AppSession getAppSession() {
        return currentAppSession;
    }

    /**
     * Permite a los controladores suscribirse para reaccionar a cambios de permisos.
     */
    public static void addSecurityListener(Runnable listener) {
        listeners.add(listener);
    }

    private static void notifyListeners() {
        Platform.runLater(() -> {
            for (Runnable listener : listeners) {
                try {
                    listener.run();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}