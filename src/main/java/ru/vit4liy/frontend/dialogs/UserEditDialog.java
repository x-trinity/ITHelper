package ru.vit4liy.frontend.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.frontend.util.AlertUtil;

public class UserEditDialog extends Dialog<User> {
    public UserEditDialog(User user) {
        setTitle("Редактировать пользователя");
        setHeaderText("Пользователь: " + user.getUsername());
        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField tfUsername = new TextField(user.getUsername());
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Оставьте пустым, чтобы не менять");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("default", "admin");
        cbRole.setValue(user.getRole() != null ? user.getRole() : "default");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Новый пароль:"), 0, 1);
        grid.add(pfPassword, 1, 1);
        grid.add(new Label("Роль:"), 0, 2);
        grid.add(cbRole, 1, 2);

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (tfUsername.getText().isBlank()) {
                    AlertUtil.error("Ошибка", "Логин обязателен!");
                    return null;
                }
                user.setUsername(tfUsername.getText().trim());
                user.setRole(cbRole.getValue());
                String newPass = pfPassword.getText();
                if (newPass != null && !newPass.isBlank()) {
                    user.setPlainPassword(newPass);
                } else {
                    user.setPlainPassword(null);
                }
                return user;
            }
            return null;
        });
    }
}