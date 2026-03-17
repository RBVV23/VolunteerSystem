package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.App;
import org.example.dao.UserDaoImpl;
import org.example.model.User;
import java.util.Optional;
import javafx.application.Platform;

public class LoginController {

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label errorLabel;

    @FXML
    public void initialize() {
        // Эта функция вызывается автоматически при загрузке окна

        // Настраиваем кнопки
        loginButton.setOnAction(event -> handleLogin());
        cancelButton.setOnAction(event -> handleCancel());
    }

    private void handleLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            showError("Введите логин и пароль");
            return;

        }

        try {
            UserDaoImpl userDao = new UserDaoImpl();
            Optional<User> userOpt = userDao.findByLoginAndPassword(login, password);

            if (userOpt.isPresent()) {
                // Успешный вход
                System.out.println("Вошел пользователь: " + userOpt.get().getFullName());
                openMainWindow(userOpt.get());
            } else {
                showError("Неверный логин или пароль");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка подключения к базе данных");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(true);

        // Таймер на 3 секунды
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> errorLabel.setVisible(false));
            } catch (InterruptedException e) {
                // ничего не делаем
            }
        }).start();
    }

    private void handleCancel() {
        // Закрываем приложение
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void openMainWindow(User user) {  // теперь принимает пользователя
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/main.fxml"));
            Scene scene = new Scene(loader.load());
//            Scene scene = new Scene(loader.load(), 1200, 700);

            // ПОЛУЧАЕМ КОНТРОЛЛЕР и ПЕРЕДАЕМ ЕМУ ПОЛЬЗОВАТЕЛЯ
            MainController controller = loader.getController();
            controller.setCurrentUser(user);  // вот здесь передаем

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Волонтерская система - Главное окно");
            // Центрируем на экране
            stage.centerOnScreen();

            // Можно задать минимальный размер
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setResizable(true);
            stage.show();



        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка загрузки главного окна");
        }
    }
}