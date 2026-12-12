package ru.vit4liy.frontend.dialogs;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.frontend.util.AlertUtil;

public class UserCreateDialog extends Dialog<User> {
    public UserCreateDialog() {
        setTitle("Новый пользователь");
        setHeaderText("Заполните данные пользователя");
        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Логин");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Пароль");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("default", "admin");
        cbRole.setValue("default");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1);
        grid.add(pfPassword, 1, 1);
        grid.add(new Label("Роль:"), 0, 2);
        grid.add(cbRole, 1, 2);

        getDialogPane().setContent(grid);
        Platform.runLater(tfUsername::requestFocus);

        setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                if (tfUsername.getText().isBlank()) {
                    AlertUtil.error("Ошибка", "Логин обязателен!");
                    return null;
                }
                if (pfPassword.getText().isBlank()) {
                    AlertUtil.error("Ошибка", "Пароль обязателен!");
                    return null;
                }
                User user = new User();
                user.setUsername(tfUsername.getText().trim());
                user.setPlainPassword(pfPassword.getText());
                user.setRole(cbRole.getValue());
                return user;
            }
            return null;
        });
    }
}