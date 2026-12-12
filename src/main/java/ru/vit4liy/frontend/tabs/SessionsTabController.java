package ru.vit4liy.frontend.tabs;

import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.vit4liy.App;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.frontend.base.BaseTabController;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.ClientUser;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class SessionsTabController extends BaseTabController {
    @FXML private TableView<Session> sessionsTable;
    @FXML private TableColumn<Session, Long> colId;
    @FXML private TableColumn<Session, String> colUsername;
    @FXML private TableColumn<Session, String> colDevice;
    @FXML private TableColumn<Session, String> colRefreshToken;

    private final ObservableList<Session> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(cd -> new SimpleLongProperty(cd.getValue().getId()).asObject());
        colUsername.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsername()));
        colDevice.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getDevice()));
        colRefreshToken.setCellValueFactory(cd -> {
            String token = cd.getValue().getRefreshToken();
            if (token == null) return new SimpleStringProperty("—");
            String shortToken = token.length() > 20 ? token.substring(0, 20) + "..." : token;
            return new SimpleStringProperty(shortToken);
        });
        sessionsTable.setItems(data);
    }

    @Override
    protected void onFirstLoad() { reload(); }

    @Override
    protected void onTabSelected() { reload(); }

    @FXML
    private void onReload() { reload(); }

    public void reload() {
        runAsync(() -> {
            try {
                List<Session> sessions = App.getInstance().bus().getSessionService().getAll(ClientUser.get());
                Platform.runLater(() -> data.setAll(sessions));
            } catch (Exception e) {
                handleError(e);
            }
        });
    }

    @FXML
    private void onRevokeSession() {
        Session s = sessionsTable.getSelectionModel().getSelectedItem();
        if (s == null) { showError("Выберите сессию"); return; }
        if (!AlertUtil.confirm("Отозвать сессию",
                "Отозвать сессию пользователя \"" + s.getUsername() + "\" на устройстве \"" + s.getDevice() + "\"?")) return;
        runAsync(() -> {
            try {
                App.getInstance().bus().getSessionService().delete(ClientUser.get(), s.getId());
                Platform.runLater(() -> {
                    AlertUtil.info("Успех", "Сессия отозвана");
                    reload();
                });
            } catch (Exception e) {
                handleError(e);
            }
        });
    }

    @Override
    public void clearData() {
        data.clear();
    }
}