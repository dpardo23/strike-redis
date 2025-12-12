package com.dpardo.strike.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class WindowManager {

    // TAMAÑOS FIJOS DE SEGURIDAD
    // Si la ventana intenta abrirse más chica que esto, la obligaremos a crecer.
    private static final double MIN_WIDTH = 1024;
    private static final double MIN_HEIGHT = 768;

    private static final String ICON_PATH = "/images/icons/trofeo.png";

    public static void openWindow(String fxmlPath, String title, Stage stageToClose) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(WindowManager.class.getResource(fxmlPath)));

            // 1. Definir tamaño inicial con el MÍNIMO SEGURO
            double width = MIN_WIDTH;
            double height = MIN_HEIGHT;

            // 2. Intentar leer el tamaño del FXML
            if (root instanceof Region) {
                Region region = (Region) root;
                double fxmlW = region.getPrefWidth();
                double fxmlH = region.getPrefHeight();

                // 3. Lógica de "Sanity Check":
                // Solo respetamos el FXML si tiene un tamaño "real" (> 200px).
                // Si devuelve 0, -1 o algo diminuto, lo ignoramos y usamos el default 1024x768.
                if (fxmlW > 200) {
                    width = fxmlW;
                }
                if (fxmlH > 200) {
                    height = fxmlH;
                }
            }

            System.out.println("📏 [WindowManager] Forzando tamaño de ventana: " + width + "x" + height);

            Stage stage = new Stage();

            // 4. Crear escena con tamaño explícito
            Scene scene = new Scene(root, width, height);

            // Cargar CSS
            try {
                String cssPath = "/com/dpardo/strike/ui/styles.css";
                if (WindowManager.class.getResource(cssPath) != null) {
                    scene.getStylesheets().add(WindowManager.class.getResource(cssPath).toExternalForm());
                }
            } catch (Exception ignored) {}

            stage.setTitle(title);
            stage.setScene(scene);

            // 5. Icono
            try {
                if (WindowManager.class.getResource(ICON_PATH) != null) {
                    stage.getIcons().add(new Image(WindowManager.class.getResourceAsStream(ICON_PATH)));
                }
            } catch (Exception ignored) {}

            // 6. FORZAR TAMAÑO EN EL STAGE TAMBIÉN (Doble seguridad)
            stage.setMinWidth(width);
            stage.setMinHeight(height);
            stage.setWidth(width);
            stage.setHeight(height);

            stage.centerOnScreen();
            stage.show();

            if (stageToClose != null) {
                stageToClose.close();
            }

        } catch (IOException e) {
            System.err.println("❌ Error abriendo ventana [" + fxmlPath + "]: " + e.getMessage());
            e.printStackTrace();
        }
    }
}