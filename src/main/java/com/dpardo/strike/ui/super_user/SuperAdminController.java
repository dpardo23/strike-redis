package com.dpardo.strike.ui.super_user;

import com.dpardo.strike.domain.SessionInfo;
import com.dpardo.strike.domain.SessionManager;
import com.dpardo.strike.domain.SessionViewModel;
import com.dpardo.strike.domain.UiComboItem;
import com.dpardo.strike.repository.SuperAdminRepository;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SuperAdminController {

    @FXML private ComboBox<UiComboItem> viewSelectorComboBox;
    @FXML private Button userInfoButton;
    @FXML private Tooltip usernameTooltip;
    @FXML private TableView<SessionViewModel> mainTableView;
    @FXML private TableColumn<SessionViewModel, Integer> pidColumn;
    @FXML private TableColumn<SessionViewModel, String> userColumn;
    @FXML private TableColumn<SessionViewModel, String> correoColumn;
    @FXML private TableColumn<SessionViewModel, Timestamp> fecCreacionColumn;
    @FXML private TableColumn<SessionViewModel, String> rolColumn;
    @FXML private TableColumn<SessionViewModel, String> uiColumn;
    @FXML private TableColumn<SessionViewModel, String> direccionIpColumn;
    @FXML private TableColumn<SessionViewModel, Integer> puertoColumn;
    @FXML private TableColumn<SessionViewModel, Timestamp> fecAsignacionColumn;
    @FXML private TableColumn<SessionViewModel, Boolean> activoColumn;

    private final SuperAdminRepository repository = new SuperAdminRepository();
    private ScheduledService<ObservableList<SessionViewModel>> sessionUpdateService;
    private final Map<String, String> uiPathMap = new HashMap<>();

    @FXML
    public void initialize() {
        setupUserInfo();
        setupComboBox();
        setupTableView();
        startSessionUpdateService();
    }

    public void stop() {
        if (sessionUpdateService != null) sessionUpdateService.cancel();
    }

    @FXML
    private void handleViewSelection() {
        UiComboItem selectedUi = viewSelectorComboBox.getValue();
        if (selectedUi != null) {
            String fxmlPath = uiPathMap.get(selectedUi.codComponente());
            if (fxmlPath != null) {
                openNewWindow(fxmlPath, selectedUi.descripcion());
            }
            Platform.runLater(() -> viewSelectorComboBox.getSelectionModel().clearSelection());
        }
    }

    @FXML
    private void handleUserInfoClick() {
        SessionInfo currentSession = SessionManager.getCurrentSession();
        if (currentSession == null) return;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setContentText("ID: " + currentSession.userId() + "\nPID: " + currentSession.pid());
        alert.showAndWait();
    }

    private void setupUserInfo() {
        SessionInfo currentSession = SessionManager.getCurrentSession();
        if (currentSession != null) {
            usernameTooltip.setText("Usuario: " + currentSession.userId());
        }
    }

    private void setupComboBox() {
        uiPathMap.put("homeBorderPane", "/com/dpardo/strike/ui/read_only/Home-view.fxml");
        uiPathMap.put("adminBorderPane", "/com/dpardo/strike/ui/data_writer/Home-admin.fxml");
        uiPathMap.put("superadminBorderPane", "/com/dpardo/strike/ui/super_user/Home-superadmin.fxml");

        try {
            SessionInfo currentSession = SessionManager.getCurrentSession();
            if (currentSession != null) {
                viewSelectorComboBox.setItems(FXCollections.observableArrayList(repository.obtenerUis(currentSession.userId())));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        viewSelectorComboBox.setOnAction(event -> handleViewSelection());
    }

    private void setupTableView() {
        pidColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().pid()).asObject());
        userColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nombreUsuario()));
        correoColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().correo()));
        fecCreacionColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().fecCreacionUsuario()));
        rolColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nombreRol()));
        uiColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().codComponenteUi()));
        direccionIpColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().direccionIp()));
        puertoColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().puerto()).asObject());
        fecAsignacionColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().fechaAsignacionRol()));
        activoColumn.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().rolActivo()).asObject());
    }

    private void startSessionUpdateService() {
        sessionUpdateService = new ScheduledService<>() {
            @Override
            protected Task<ObservableList<SessionViewModel>> createTask() {
                return new Task<>() {
                    @Override
                    protected ObservableList<SessionViewModel> call() throws Exception {
                        return FXCollections.observableArrayList(repository.obtenerSesionesActivas());
                    }
                };
            }
        };
        sessionUpdateService.setPeriod(Duration.seconds(3));
        sessionUpdateService.setOnSucceeded(event -> mainTableView.setItems(sessionUpdateService.getValue()));
        sessionUpdateService.start();
    }

    private void openNewWindow(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));

            root.setOpacity(0.0);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            stage.show();
            fadeIn.play();
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
        }
    }
}