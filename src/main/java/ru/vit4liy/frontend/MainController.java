package ru.vit4liy.frontend;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import ru.vit4liy.App;
import ru.vit4liy.frontend.base.BaseTabController;
import ru.vit4liy.frontend.tabs.*;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.ApplicationFeatures;
import ru.vit4liy.frontend.util.AuthTokenStore;
import ru.vit4liy.frontend.util.ClientUser;
import ru.vit4liy.it72h.lib.logger.output.Output;
import ru.vit4liy.it72h.lib.logger.output.OutputPreset;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainController {
    @FXML private TabPane tabPane;
    @FXML private Tab locationsTab;
    @FXML private Tab devicesTab;
    @FXML private Tab employeesTab;
    @FXML private Tab dictionariesTab;
    @FXML private Tab dataEntryTab;
    @FXML private Tab usersTab;
    @FXML private Tab sessionsTab;

    @FXML private Label lblUserInfo;
    @FXML private Text txtLogout;

    @FXML private LocationsTabController locationsController;
    @FXML private DevicesTabController devicesController;
    @FXML private EmployeesTabController employeesController;
    @FXML private DictionariesTabController dictionariesController;
    @FXML private DataEntryController dataEntryController;
    @FXML private UsersTabController usersController;
    @FXML private SessionsTabController sessionsController;

    private final Map<Tab, String> tabPermissionMap = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        updateUserInfo();

        tabPermissionMap.put(locationsTab, "location.tab");
        tabPermissionMap.put(devicesTab, "device.tab");
        tabPermissionMap.put(employeesTab, "employee.tab");
        tabPermissionMap.put(dictionariesTab, "dictionaries.tab");
        tabPermissionMap.put(dataEntryTab, "data_entry.tab");
        tabPermissionMap.put(usersTab, "user.tab");
        tabPermissionMap.put(sessionsTab, "session.tab");

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            BaseTabController controller = resolveController(newTab);
            if (controller != null) controller.handleTabSelected();
        });
        Tab first = tabPane.getSelectionModel().getSelectedItem();
        BaseTabController controller = resolveController(first);
        if (controller != null) controller.handleTabSelected();
    }

    public void updateUserInfo() {
        if (AuthTokenStore.isLoggedIn()) {
            String username = AuthTokenStore.getCurrentUsername();
            String role = AuthTokenStore.getCurrentRoleDisplayName();
            if (lblUserInfo != null) {
                lblUserInfo.setText(username + " (" + role + ")");
            }
            if (txtLogout != null) {
                txtLogout.setOnMouseClicked(e -> onLogout());
            }
        }
    }

    private BaseTabController resolveController(Tab tab) {
        if (tab == locationsTab) return locationsController;
        if (tab == devicesTab) return devicesController;
        if (tab == employeesTab) return employeesController;
        if (tab == dictionariesTab) return dictionariesController;
        if (tab == dataEntryTab) return dataEntryController;
        if (tab == usersTab) return usersController;
        if (tab == sessionsTab) return sessionsController;
        return null;
    }

    public void clearAllData() {
        if (locationsController != null) locationsController.clearData();
        if (devicesController != null) devicesController.clearData();
        if (employeesController != null) employeesController.clearData();
        if (dictionariesController != null) dictionariesController.clearData();
        if (dataEntryController != null) dataEntryController.clearData();
        if (usersController != null) usersController.clearData();
        if (sessionsController != null) sessionsController.clearData();
    }

    public void applyPermissions() {
        if (!AuthTokenStore.isLoggedIn()) return;

        List<Tab> visibleTabs = new ArrayList<>();
        for (Map.Entry<Tab, String> entry : tabPermissionMap.entrySet()) {
            Tab tab = entry.getKey();
            String permission = entry.getValue();
            if (permission == null || AuthTokenStore.hasPermission(permission)) {
                visibleTabs.add(tab);
            }
        }

        tabPane.getTabs().setAll(visibleTabs);

        if (dictionariesController != null) {
            dictionariesController.applyPermissions();
        }

        if (!tabPane.getTabs().isEmpty() && tabPane.getSelectionModel().getSelectedItem() == null) {
            tabPane.getSelectionModel().selectFirst();
        }
    }

    public void refreshAllTabs() {
        if (locationsController != null) locationsController.reloadTree();
        if (devicesController != null) devicesController.reload();
        if (employeesController != null) employeesController.reload();
        if (dictionariesController != null) dictionariesController.reloadAll();
        if (dataEntryController != null) dataEntryController.loadInitialData();
        if (usersController != null) usersController.reload();
        if (sessionsController != null) sessionsController.reload();
    }

    @FXML
    private void onImportOverwrite() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл для импорта");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("ITH файлы", "*.ith"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            if (AlertUtil.confirm("Импорт (затирание)",
                    "Все текущие данные будут удалены и заменены данными из файла. Продолжить?")) {
                ApplicationFeatures.runAsync(() -> {
                    try {
                        App.getInstance()
                                .getModuleLoader()
                                .getDistributionModule()
                                .getImportService()
                                .importAll(ClientUser.get(), file, true);
                        Platform.runLater(() -> {
                            AlertUtil.info("Успех", "Данные успешно импортированы");
                            refreshAllTabs();
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> AlertUtil.errorWithStack("Ошибка импорта", e));
                    }
                });
            }
        }
    }

    @FXML
    private void onImportAppend() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл для импорта");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("ITH файлы", "*.ith"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            if (AlertUtil.confirm("Импорт (добавочный)",
                    "Данные из файла будут добавлены к существующим. Продолжить?")) {
                ApplicationFeatures.runAsync(() -> {
                    try {
                        App.getInstance()
                                .getModuleLoader()
                                .getDistributionModule()
                                .getImportService()
                                .importAll(ClientUser.get(), file, false);
                        Platform.runLater(() -> {
                            AlertUtil.info("Успех", "Данные успешно добавлены");
                            refreshAllTabs();
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> AlertUtil.errorWithStack("Ошибка импорта", e));
                    }
                });
            }
        }
    }

    @FXML
    private void onExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить файл экспорта");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("ITH файлы", "*.ith"));
        fileChooser.setInitialFileName("export_" + System.currentTimeMillis() + ".ith");
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            ApplicationFeatures.runAsync(() -> {
                try {
                    App.getInstance()
                            .getModuleLoader()
                            .getDistributionModule()
                            .getExportService()
                            .exportAll(ClientUser.get(), file);
                    Platform.runLater(() -> AlertUtil.info("Успех", "Данные успешно экспортированы в " + file.getName()));
                } catch (Exception e) {
                    Platform.runLater(() -> AlertUtil.errorWithStack("Ошибка экспорта", e));
                }
            });
        }
    }

    @FXML
    private void onFullDelete(){
        ApplicationFeatures.runAsync(() -> {
            try {
                App.getInstance()
                        .getModuleLoader()
                        .getBus()
                        .getDatabaseService()
                        .removeAll(ClientUser.get());
                Platform.runLater(() -> {
                    AlertUtil.info("Успех", "Данные успешно удалены!");
                    refreshAllTabs();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.errorWithStack("Ошибка удаления данных", e));
            }
        });
    }

    @FXML
    private void onLightTheme() {
        if (tabPane.getScene() != null) {
            tabPane.getScene().getRoot().getStyleClass().remove("dark");
            App.getConfig().set("theme", "light");
            saveConfig();
            App.getLogger().out(Output.of(OutputPreset.DEFAULT, "Theme changed to light"));
        }
    }

    @FXML
    private void onDarkTheme() {
        if (tabPane.getScene() != null) {
            tabPane.getScene().getRoot().getStyleClass().add("dark");
            App.getConfig().set("theme", "dark");
            saveConfig();
            App.getLogger().out(Output.of(OutputPreset.DEFAULT, "Theme changed to dark"));
        }
    }

    @FXML
    private void onLogout() {
        if (!AlertUtil.confirm("Выход из системы", "Вы действительно хотите выйти из учетной записи?")) {
            return;
        }
        try {
            Frontend frontend = App.getInstance().getModuleLoader().getFrontend();
            if (frontend != null) {
                frontend.logout();
            }
        } catch (Exception e) {
            AlertUtil.errorWithStack("Ошибка выхода", e);
        }
    }

    private void saveConfig() {
        try {
            App.getConfig().save();
        } catch (Exception e) {
            App.getLogger().out(Output.of(OutputPreset.ERROR, "Can't change theme: " + e.getMessage()));
        }
    }
}