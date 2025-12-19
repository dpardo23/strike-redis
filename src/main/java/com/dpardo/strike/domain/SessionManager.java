package com.dpardo.strike.domain;

import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

public final class SessionManager {

    private static SessionInfo currentSessionInfo;
    private static AppSession currentAppSession;

    // Lista de oyentes (Controllers) suscritos a cambios de seguridad
    private static final List<Runnable> listeners = new ArrayList<>();

    private SessionManager() {}


    public static void setCurrentSession(SessionInfo sessionInfo) {
        currentSessionInfo = sessionInfo;
    }

    public static SessionInfo getCurrentSession() {
        return currentSessionInfo;
    }


    public static Integer getCurrentUserId() {
        return currentSessionInfo != null ? currentSessionInfo.userId() : null;
    }

    // Redis/AppSession


    public static void setAppSession(AppSession appSession) {
        currentAppSession = appSession;
        notifyListeners();
    }

    public static AppSession getAppSession() {
        return currentAppSession;
    }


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