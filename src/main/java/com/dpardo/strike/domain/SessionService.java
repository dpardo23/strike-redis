package com.dpardo.strike.domain;

import com.dpardo.strike.repository.DatabaseConnection;
import com.dpardo.strike.repository.RedisClient;
import com.google.gson.Gson;
import redis.clients.jedis.Jedis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class SessionService {

    private static final Gson gson = new Gson();
    private static final int SESSION_TTL = 3600; // 1 hora en segundos

    /**
     * Crea la sesión leyendo todo de Postgres y guardándolo en Redis.
     */
    public AppSession createAndCacheSession(int userId, String username, String fullName, String ip) {
        // 1. Obtener Roles y UIs desde BD
        Set<String> roles = fetchRoles(userId);
        Set<String> uis = fetchAllowedUis(userId);

        // 2. Crear Objeto
        AppSession session = new AppSession(userId, username, fullName, ip, roles, uis);

        // 3. Guardar JSON en Redis
        saveToRedis(session);

        return session;
    }

    public void saveToRedis(AppSession session) {
        try (Jedis jedis = RedisClient.getInstance().getPool().getResource()) {
            String key = "strike:session:" + session.getUserId();
            String json = gson.toJson(session);
            jedis.setex(key, SESSION_TTL, json);
            System.out.println("✅ [REDIS] Sesión guardada/actualizada para usuario ID: " + session.getUserId());
        } catch (Exception e) {
            System.err.println("❌ Error guardando en Redis: " + e.getMessage());
        }
    }

    /**
     * Llamado por el "Demonio" cuando Postgres avisa de un cambio.
     */
    // ... imports ...

    public void refreshSessionInBackground(int userId) {
        System.out.println("🔄 [REFRESH] Recalculando permisos para ID: " + userId);

        // Verificar si el usuario actualizado es el que está logueado en esta máquina
        Integer currentId = SessionManager.getCurrentUserId();

        // Si no hay nadie logueado o el ID no coincide, solo actualizamos Redis y salimos
        if (currentId == null || currentId != userId) {
            // Lógica para actualizar solo Redis (opcional, o implementar fetch completo)
            return;
        }

        // Si es el usuario actual, hacemos el fetch completo desde BD
        String sql = "SELECT nombre_usuario, nombre, apellidos FROM public.\"user\" WHERE id_user = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String username = rs.getString("nombre_usuario");
                String fullname = rs.getString("nombre") + " " + rs.getString("apellidos");

                // 1. Recalcular y guardar en Redis
                AppSession newSession = createAndCacheSession(userId, username, fullname, "UPDATED_LIVE");

                // 2. IMPORTANTE: Actualizar la memoria local para que la UI reaccione
                SessionManager.setAppSession(newSession);

                System.out.println("✨ [UI UPDATE] Permisos actualizados en tiempo real para: " + username);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- Helpers de Base de Datos ---

    private Set<String> fetchRoles(int userId) {
        Set<String> roles = new HashSet<>();
        String sql = "SELECT r.nombre FROM public.rol r " +
                "JOIN public.user_rol ur ON r.id_rol = ur.id_rol " +
                "WHERE ur.id_user = ? AND ur.activo = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) roles.add(rs.getString("nombre"));
        } catch (Exception e) { e.printStackTrace(); }
        return roles;
    }

    private Set<String> fetchAllowedUis(int userId) {
        Set<String> uis = new HashSet<>();
        // Esta consulta navega user -> rol -> permiso -> ui
        String sql = "SELECT DISTINCT ui.cod_componente " +
                "FROM public.user_rol ur " +
                "JOIN public.rol_permission rp ON ur.id_rol = rp.id_rol " +
                "JOIN public.permission_ui pu ON rp.id_permission = pu.id_permission " +
                "JOIN public.ui ui ON pu.id_ui = ui.id_ui " +
                "WHERE ur.id_user = ? AND ur.activo = true AND rp.activo = true AND pu.activo = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) uis.add(rs.getString("cod_componente"));
        } catch (Exception e) { e.printStackTrace(); }
        return uis;
    }
}