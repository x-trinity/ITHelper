package ru.vit4liy.frontend.tabs;

import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.vit4liy.App;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.frontend.base.BaseTabController;
import ru.vit4liy.frontend.dialogs.UserCreateDialog;
import ru.vit4liy.frontend.dialogs.UserEditDialog;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.ClientUser;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class UsersTabController extends BaseTabController {
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colRole;

    private final ObservableList<User> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(cd -> new SimpleLongProperty(cd.getValue().getId()).asObject());
        colUsername.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsername()));
        colRole.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getRole()));
        usersTable.setItems(data);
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
                List<User> users = App.getInstance().bus().getUserService().getAll(ClientUser.get());
                Platform.runLater(() -> data.setAll(users));
            } catch (Exception e) {
                handleError(e);
            }
        });
    }

    @FXML
    private void onAddUser() {
        UserCreateDialog dialog = new UserCreateDialog();
        dialog.showAndWait().ifPresent(user -> {
            runAsync(() -> {
                try {
                    App.getInstance().bus().getUserService().create(ClientUser.get(), user);
                    Platform.runLater(() -> {
                        AlertUtil.info("Успех", "Пользователь создан");
                        reload();
                    });
                } catch (Exception e) {
                    handleError(e);
                }
            });
        });
    }

    @FXML
    private void onEditUser() {
        User u = usersTable.getSelectionModel().getSelectedItem();
        if (u == null) { showError("Выберите пользователя"); return; }
        UserEditDialog dialog = new UserEditDialog(u);
        dialog.showAndWait().ifPresent(updated -> {
            runAsync(() -> {
                try {
                    App.getInstance().bus().getUserService().update(ClientUser.get(), updated);
                    Platform.runLater(() -> {
                        AlertUtil.info("Успех", "Пользователь обновлён");
                        reload();
                    });
                } catch (Exception e) {
                    handleError(e);
                }
            });
        });
    }

    @FXML
    private void onDeleteUser() {
        User u = usersTable.getSelectionModel().getSelectedItem();
        if (u == null) { showError("Выберите пользователя"); return; }
        if ("admin".equals(u.getUsername())) {
            showError("Нельзя удалить пользователя admin!");
            return;
        }
        if (!AlertUtil.confirm("Удаление", "Удалить пользователя \"" + u.getUsername() + "\"?")) return;
        runAsync(() -> {
            try {
                App.getInstance().bus().getUserService().delete(ClientUser.get(), u.getId());
                Platform.runLater(() -> {
                    AlertUtil.info("Успех", "Пользователь удалён");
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