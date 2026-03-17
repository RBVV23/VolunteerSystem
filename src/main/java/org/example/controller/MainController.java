package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.dao.RequestDao;
import org.example.model.BaseRequest;
import org.example.model.User;
import org.example.model.Role;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Label;
import javafx.geometry.Side;
import org.example.model.RequestStatus;
import javafx.scene.control.ListCell;
import javafx.beans.property.SimpleStringProperty;
import java.util.List;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.application.Platform;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXMLLoader;           // нужен для FXMLLoader
import org.example.App;                   // нужен для App.class
import javafx.scene.control.Dialog;       // для Dialog
import javafx.scene.control.DialogPane;   // для DialogPane
import javafx.scene.control.ButtonType;   // для ButtonType
import jakarta.persistence.EntityManager; // для EntityManager
import org.example.controller.RequestFormController;
import javafx.scene.layout.Region;
import java.util.Map;
import java.util.HashMap;  // если используешь HashMap
import javafx.scene.control.ButtonBar;
import java.util.stream.Collectors;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;

public class MainController implements Initializable {

    @FXML private ComboBox<String> typeFilter;
    @FXML private Button resetFilterButton;
    @FXML private TableView<BaseRequest> requestsTable;
    @FXML private TableColumn<BaseRequest, String> numberColumn;
    @FXML private TableColumn<BaseRequest, String> typeColumn;
    @FXML private TableColumn<BaseRequest, String> itemsColumn;
    @FXML private TableColumn<BaseRequest, String> authorColumn;
    @FXML private TableColumn<BaseRequest, String> assigneeColumn;
    @FXML private TableColumn<BaseRequest, String> statusColumn;
    @FXML private TableColumn<BaseRequest, LocalDate> dateColumn;
    @FXML private TableColumn<BaseRequest, String> commentColumn;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearSearchButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button refreshButton;
    @FXML private Label totalCountLabel;
    @FXML private ComboBox<RequestStatus> statusFilter;
    @FXML private ComboBox<User> authorFilter;
    @FXML private ComboBox<User> assigneeFilter;
    @FXML private Button resetFiltersButton;
    @FXML private Button aboutButton;
    @FXML private TitledPane filterPane;

    // Текущие значения фильтров
    private String currentTypeFilter = "Все";
    private RequestStatus currentStatusFilter = null;
    private User currentAuthorFilter = null;
    private User currentAssigneeFilter = null;

    private ObservableList<BaseRequest> requestData = FXCollections.observableArrayList();
    private RequestDao requestDao;
    private User currentUser;  // добавить это поле



    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("Пользователь: " + user.getFullName());
        setupPermissions();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Создаем DAO для работы с БД
        requestDao = new RequestDao();


        // ===== НАСТРОЙКА КОЛОНОК ТАБЛИЦЫ =====
        // Простые поля
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("requestNumber"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateColumn.setCellFactory(column -> new TableCell<BaseRequest, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM", new Locale("ru"));
                    setText(date.format(formatter));
                }
            }
        });
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

        // Тип (из класса наследника)
        typeColumn.setCellValueFactory(cellData -> {
            BaseRequest request = cellData.getValue();
            String type = request.getClass().getSimpleName().replace("Request", "");
            return new SimpleStringProperty(type);
        });

        // Автор (из связанного объекта User)
        authorColumn.setCellValueFactory(cellData -> {
            String author = cellData.getValue().getCreatedBy().getFullName();
            return new SimpleStringProperty(author);
        });

        // Исполнитель (может быть null)
        assigneeColumn.setCellValueFactory(cellData -> {
            if (cellData.getValue().getAssignedTo() != null) {
                return new SimpleStringProperty(cellData.getValue().getAssignedTo().getFullName());
            } else {
                return new SimpleStringProperty("");
            }
        });

        // Состав заявки (предметы)
        itemsColumn.setCellValueFactory(cellData -> {
            return new SimpleStringProperty(cellData.getValue().getItemsDisplay());
        });

        // Настройка переноса текста в колонке "Состав"
        itemsColumn.setCellFactory(tc -> new TableCell<BaseRequest, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label label = new Label(item);
                    label.setWrapText(true);
                    label.setPrefWidth(itemsColumn.getWidth() - 10);  // вместо setMaxWidth
                    label.setMaxHeight(80);
                    setGraphic(label);
                    setText(null);
                }
            }
        });

        // Аналогично для колонки "Комментарий"
        commentColumn.setCellFactory(tc -> new TableCell<BaseRequest, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label label = new Label(item);
                    label.setWrapText(true);
                    label.setMaxWidth(commentColumn.getWidth() - 10);
                    label.setMaxHeight(80);
                    setGraphic(label);
                    setText(null);
                }
            }
        });

        // Автоматическая высота строк
        requestsTable.setFixedCellSize(Region.USE_COMPUTED_SIZE);

        // ===== НАСТРОЙКА ФИЛЬТРОВ =====

        // 1. Фильтр по типу
        typeFilter.getItems().addAll("Все", "PICKUP", "CDEK", "PODOLSK");
        typeFilter.setValue("Все");  // значение по умолчанию

        // 2. Фильтр по статусу
        statusFilter.getItems().addAll(RequestStatus.values());
        statusFilter.setValue(null);  // null = "Все статусы"

        // 3. Фильтр по автору
        List<User> authors = requestDao.findAllAuthors();
        authorFilter.setItems(FXCollections.observableArrayList(authors));
        authorFilter.setValue(null);  // null = "Все авторы"

        // Как отображать пользователя в выпадающем списке
        authorFilter.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                } else {
                    setText(user.getFullName());
                }
            }
        });

        // Что показывать в самой кнопке фильтра
        authorFilter.setButtonCell(new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText("Все авторы");
                } else {
                    setText(user.getFullName());
                }
            }
        });

        // 4. Фильтр по исполнителю (аналогично автору)
        List<User> assignees = requestDao.findAllAssignees();
        assigneeFilter.setItems(FXCollections.observableArrayList(assignees));
        assigneeFilter.setValue(null);  // null = "Все исполнители"

        assigneeFilter.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.getFullName());
            }
        });

        assigneeFilter.setButtonCell(new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? "Все исполнители" : user.getFullName());
            }
        });

        // ===== ПРИВЯЗКА ДЕЙСТВИЙ К ФИЛЬТРАМ =====
        typeFilter.setOnAction(event -> applyFilters());
        statusFilter.setOnAction(event -> applyFilters());
        authorFilter.setOnAction(event -> applyFilters());
        assigneeFilter.setOnAction(event -> applyFilters());



        // ===== КНОПКА СБРОСА ФИЛЬТРОВ =====
        resetFiltersButton.setOnAction(event -> {
            typeFilter.setValue("Все");
            statusFilter.setValue(null);
            authorFilter.setValue(null);
            assigneeFilter.setValue(null);
            loadData();  // применяем пустые фильтры
            Platform.runLater(() -> {
                if (!requestData.isEmpty()) {
                    requestsTable.scrollTo(requestData.size() - 1);
                }
            });
        });

        // ===== НАСТРОЙКА КНОПОК =====
        refreshButton.setOnAction(event -> loadData());
        searchButton.setOnAction(event -> searchRequests());
        clearSearchButton.setOnAction(event -> clearSearch());
        deleteButton.setOnAction(event -> deleteRequest());
        addButton.setOnAction(event -> addRequest());
        editButton.setOnAction(event -> editRequest());
        aboutButton.setOnAction(event -> showAbout());
        statisticsButton.setOnAction(event -> showStatistics());
        logoutButton.setOnAction(event -> logout());
        assignButton.setOnAction(event -> assignExecutor());

        // Двойной клик по строке таблицы
        requestsTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && requestsTable.getSelectionModel().getSelectedItem() != null) {
                showRequestDetails();
            }
        });


        // загрузка данных и сортировка
        loadData();
        dateColumn.setSortType(TableColumn.SortType.ASCENDING);
        idColumn.setSortType(TableColumn.SortType.ASCENDING);
        requestsTable.getSortOrder().addAll(dateColumn, idColumn);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        requestsTable.sort();

        // Слушатель раскрытия панели фильтров
        filterPane.expandedProperty().addListener((obs, wasExpanded, isNowExpanded) -> {
            // Даем время на перерисовку
            Platform.runLater(() -> {
                if (!requestData.isEmpty()) {
                    requestsTable.scrollTo(requestData.size() - 1);
                }
            });
        });

        // В initialize() после настройки таблицы
        requestsTable.sortPolicyProperty().addListener((obs, oldPolicy, newPolicy) -> {
            forceScrollToLast();
        });


    }

    private void loadData() {
        requestData.clear();
        requestData.addAll(requestDao.findAll());
        requestsTable.setItems(requestData);

        // Принудительно применяем сортировку
        requestsTable.sort();

        if (!requestData.isEmpty()) {
            requestsTable.scrollTo(requestData.size() - 1);
        }
//        ensureScrollAtBottom();
        forceScrollToLast();
        updateCount();
    }

    private void searchRequests() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadData();
            return;
        }

        requestData.clear();
        requestData.addAll(requestDao.search(query));
        requestsTable.setItems(requestData);
        // Прокрутка в конец результатов поиска
        if (!requestData.isEmpty()) {
            requestsTable.scrollTo(requestData.size() - 1);
        }
//        ensureScrollAtBottom();
        forceScrollToLast();
        updateCount();
    }

    private void clearSearch() {
        searchField.clear();

        System.out.println("=== CLEAR SEARCH ===");
        loadData();
    }

    private void updateCount() {
        totalCountLabel.setText(String.valueOf(requestData.size()));
    }

    private void applyFilters() {
        String type = typeFilter.getValue();
        RequestStatus status = statusFilter.getValue();
        User author = authorFilter.getValue();
        User assignee = assigneeFilter.getValue();

        requestData.clear();
        requestData.addAll(requestDao.filter(
                "Все".equals(type) ? null : type,
                status,
                author,
                assignee
        ));
        requestsTable.setItems(requestData);
        // Прокрутка в конец результатов поиска
        if (!requestData.isEmpty()) {
            requestsTable.scrollTo(requestData.size() - 1);
        }
//        ensureScrollAtBottom();
        forceScrollToLast();
        updateCount();
    }

    @FXML
    private Button logoutButton;

    @FXML
    private void logout() {
        // Подтверждение (опционально)
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Выход");
        confirm.setHeaderText("Завершение сеанса");
        confirm.setContentText("Вы уверены, что хотите выйти?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                // Возвращаемся к окну логина
                FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/login.fxml"));
                Scene scene = new Scene(loader.load());

                Stage stage = (Stage) logoutButton.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Волонтерская система - Вход");
                stage.setResizable(false);
                stage.centerOnScreen();
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Ошибка", "Не удалось вернуться к окну входа");
            }
        }
    }

    @FXML
    private void showRequestDetails() {
        BaseRequest selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заявку для просмотра");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/request_form.fxml"));
            DialogPane dialogPane = loader.load();

            RequestFormController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setEditingRequest(selected);
            controller.setViewOnlyMode(true);

            // Одна кнопка ОК
            dialogPane.getButtonTypes().clear();
            dialogPane.getButtonTypes().add(ButtonType.OK);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Просмотр заявки");
            dialog.setDialogPane(dialogPane);
            dialog.setResizable(true);

            // Можно даже не обрабатывать результат, просто закрыть
            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть просмотр");
        }
    }

    @FXML
    private void deleteRequest() {
        BaseRequest selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заявку для удаления");
            return;
        }
        // Проверка прав для заявочника
        if (currentUser.getRole() == Role.REQUEST_ADMIN) {
            if (!selected.getCreatedBy().getId().equals(currentUser.getId())) {
                showAlert("Ошибка", "Вы можете удалять только свои заявки");
                return;
            }
        }

        // Подтверждение
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удаление заявки");
        confirm.setContentText("Вы уверены, что хотите удалить заявку " + selected.getRequestNumber() + "?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            requestDao.delete(selected);
            loadData();  // обновляем таблицу
            showAlert("Успех", "Заявка удалена");
        }
    }

    @FXML
    private void showAbout() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/about.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Об авторе");
            stage.setScene(new Scene(root));
            stage.setResizable(false);  // запрет растяжения
            stage.initModality(Modality.APPLICATION_MODAL); // блокирует главное окно
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть окно 'Об авторе'");
        }
    }

    @FXML
    private void editRequest() {
        BaseRequest selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заявку для редактирования");
            return;
        }
        // Проверка прав для заявочника
        if (currentUser.getRole() == Role.REQUEST_ADMIN) {
            if (!selected.getCreatedBy().getId().equals(currentUser.getId())) {
                showAlert("Ошибка", "Вы можете редактировать только свои заявки");
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/request_form.fxml"));
            DialogPane dialogPane = loader.load();

            RequestFormController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.setEditingRequest(selected);  // передаем редактируемую заявку для заполнения формы

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Редактирование заявки");
            dialog.setDialogPane(dialogPane);
            dialog.setResizable(true);

            dialog.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        // Создаем новый объект с правильным типом, но со старым ID
                        BaseRequest updatedRequest = controller.createUpdatedRequest(selected);


                        System.out.println("=== ОТЛАДКА РЕДАКТИРОВАНИЯ ===");
                        System.out.println("Старый ID: " + selected.getId());
                        System.out.println("Новый ID: " + updatedRequest.getId());
                        System.out.println("Тип: " + updatedRequest.getClass().getSimpleName());
                        System.out.println("Номер: " + updatedRequest.getRequestNumber());

                        // Сохраняем изменения в БД
                        requestDao.update(updatedRequest);

                        // Обновляем таблицу
                        loadData();
                        showAlert("Успех", "Заявка обновлена");

                    } catch (Exception e) {
                        e.printStackTrace();
                        showAlert("Ошибка", "Не удалось сохранить изменения: " + e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму редактирования: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void addRequest() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/request_form.fxml"));
            DialogPane dialogPane = loader.load();

            RequestFormController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setResizable(true);
            dialog.setTitle("Новая заявка");
            dialog.setDialogPane(dialogPane);

            // Ждем результат, но не закрываем диалог автоматически
            dialog.setResultConverter(button -> {
                if (button == ButtonType.OK) {
                    BaseRequest newRequest = controller.getNewRequest();
                    if (newRequest != null) {
                        // Сохраняем заявку
                        EntityManager em = requestDao.getFactory().createEntityManager();
                        try {
                            em.getTransaction().begin();
                            em.persist(newRequest);
                            em.getTransaction().commit();
                            loadData();
                            return button; // закрываем диалог
                        } finally {
                            em.close();
                        }
                    }
                }
                return null; // не закрываем диалог
            });

            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть форму: " + e.getMessage());
        }
    }

    private void setupPermissions() {
        if (currentUser == null) return;

        Role role = currentUser.getRole();
        System.out.println("Настройка прав для роли: " + role);

        switch (role) {
            case DUTY_ADMIN:
                // Дежурный может всё
                addButton.setVisible(true);
                editButton.setVisible(true);
                deleteButton.setVisible(true);
                assignButton.setVisible(true);  // ← кнопка назначения
                break;

            case REQUEST_ADMIN:
                // Заявочник может добавлять, редактировать/удалять только свои
                addButton.setVisible(true);
                editButton.setVisible(true);
                deleteButton.setVisible(true);
                assignButton.setVisible(false);  // ← не видит
                break;

            case VOLUNTEER:
                // Волонтер только смотрит
                statisticsButton.setVisible(true);
                addButton.setVisible(false);
                editButton.setVisible(false);
                deleteButton.setVisible(false);
                assignButton.setVisible(false);  // ← не видит
                break;
        }
    }

    @FXML
    private void showStatistics() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/statistics.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Статистика");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось открыть окно статистики");
        }
    }

    @FXML
    private Button statisticsButton;

    @FXML
    private TableColumn<BaseRequest, Long> idColumn;

    private void ensureScrollAtBottom() {
        Platform.runLater(() -> {
            // Даже если данных нет, сбрасываем прокрутку в 0
            if (requestData.isEmpty()) {
                requestsTable.scrollTo(0);
            } else {
                requestsTable.scrollTo(requestData.size() - 1);
            }
        });
    }

    private void forceScrollToLast() {
        Platform.runLater(() -> {
            if (!requestData.isEmpty()) {
                // Прокручиваем к последней заявке
                requestsTable.scrollTo(requestData.size() - 1);

                // Небольшой костыль: прокручиваем дважды для надёжности
                Platform.runLater(() -> {
                    if (!requestData.isEmpty()) {
                        requestsTable.scrollTo(requestData.size() - 1);
                    }
                });
            }
        });
    }

    @FXML private Button assignButton;

    @FXML
    private void assignExecutor() {
        BaseRequest selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите заявку");
            return;
        }

        if (currentUser.getRole() != Role.DUTY_ADMIN) {
            showAlert("Ошибка", "Только дежурный может назначать исполнителя");
            return;
        }

        try {
            List<User> volunteers = requestDao.findAllVolunteers();

            if (volunteers.isEmpty()) {
                showAlert("Ошибка", "Нет доступных волонтёров");
                return;
            }

            // Создаём список имён для отображения
            List<String> volunteerNames = volunteers.stream()
                    .map(User::getFullName)
                    .collect(Collectors.toList());

            ChoiceDialog<String> dialog = new ChoiceDialog<>(volunteerNames.get(0), volunteerNames);
            dialog.setTitle("Назначение исполнителя");
            dialog.setHeaderText("Выберите волонтёра для заявки " + selected.getRequestNumber());
            dialog.setContentText("Волонтёр:");

            // Убираем кнопку Cancel, оставляем только OK и крестик
            dialog.getDialogPane().getButtonTypes().remove(ButtonType.CANCEL);

            dialog.showAndWait().ifPresent(selectedName -> {
                User selectedVolunteer = volunteers.stream()
                        .filter(u -> u.getFullName().equals(selectedName))
                        .findFirst()
                        .orElse(null);

                if (selectedVolunteer != null) {
                    selected.setAssignedTo(selectedVolunteer);

                    if (selected.getStatus() == RequestStatus.NEW) {
                        selected.setStatus(RequestStatus.IN_PROGRESS);
                    }

                    requestDao.update(selected);
                    loadData();
                    showAlert("Успех", "Исполнитель назначен");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить список волонтёров");
        }
    }


}