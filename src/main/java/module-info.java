module com.dpardo.strike {
    // --- JavaFX ---
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // --- Ikonli (Iconos) ---
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.core;
    uses org.kordamp.ikonli.IkonProvider;

    // --- Base de Datos (Postgres) ---
    requires java.sql;
    requires org.postgresql.jdbc; // Necesario para que el driver JDBC sea visible

    // --- REDIS (Jedis) ---
    requires redis.clients.jedis;
    requires org.apache.commons.pool2; // Dependencia interna crítica de Jedis

    // --- JSON (Gson) ---
    requires com.google.gson;

    // --- Exportar paquete principal (Para que el Launcher funcione) ---
    exports com.dpardo.strike;
    exports com.dpardo.strike.domain; // Exportamos el dominio para uso general

    // --- APERTURA DE PAQUETES (Reflexión) ---

    // Abrir controladores a JavaFX (para que @FXML funcione)
    opens com.dpardo.strike.ui.login to javafx.fxml;
    opens com.dpardo.strike.ui.read_only to javafx.fxml;
    opens com.dpardo.strike.ui.data_writer to javafx.fxml;
    opens com.dpardo.strike.ui.super_user to javafx.fxml;

    // CRÍTICO: Abrir el dominio a GSON para que pueda convertir AppSession a JSON
    // y a JavaFX para las TableView
    opens com.dpardo.strike.domain to javafx.base, com.google.gson;
}