package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.model.*;

import java.net.URL;
import java.util.ResourceBundle;
import org.example.dao.RequestDao;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;
import javafx.beans.property.SimpleStringProperty;
import org.example.model.Item;
import org.example.model.RequestItem;
import java.util.List;

import javafx.scene.layout.HBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;

public class RequestFormController implements Initializable {

    @FXML private TextField numberField;
    @FXML private ComboBox<RequestType> typeComboBox;
    @FXML private ComboBox<RequestStatus> statusComboBox;
    @FXML private TextField commentField;

    // Поля для CDEK
    @FXML private VBox cdekFields;
    @FXML private TextField cdekAddressField;
    @FXML private TextField recipientField;


    // Поля для PODOLSK
    @FXML private VBox podolskFields;
    @FXML private TextArea deliveryAddressField;
//    @FXML private TextField courierNameField;

    @FXML private ComboBox<Item> itemComboBox;
    @FXML private TextField quantityField;
    @FXML private Button addItemButton;
    @FXML private TableView<RequestItem> itemsTable;
    @FXML private TableColumn<RequestItem, String> itemNameColumn;
    @FXML private TableColumn<RequestItem, Integer> itemQuantityColumn;
//    @FXML private TableColumn<RequestItem, String> itemDescriptionColumn;
    @FXML private TableColumn<RequestItem, Void> itemActionColumn;  // вместо itemDeleteColumn
    @FXML private ComboBox<User> authorComboBox;
    @FXML private HBox authorTextContainer;
    @FXML private Label authorLabel;
    @FXML private HBox authorComboContainer;


    private ObservableList<RequestItem> itemData = FXCollections.observableArrayList();
    private RequestDao requestDao;

    private User currentUser;
    private BaseRequest editingRequest; // если null - создаем новую, иначе редактируем

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        requestDao = new RequestDao();

        // Устанавливаем статус по умолчанию
        statusComboBox.setValue(RequestStatus.NEW);

        // Заполняем комбобоксы
        typeComboBox.getItems().addAll(RequestType.values());
        statusComboBox.getItems().addAll(RequestStatus.values());

        // ИНИЦИАЛИЗАЦИЯ ПРЕДМЕТОВ (новая строка)
        initializeItems();

        // Настройка выбора автора
        List<User> admins = requestDao.findAllRequestAdmins();
        ObservableList<User> observableAdmins = FXCollections.observableArrayList(admins);
        authorComboBox.setItems(observableAdmins);


        // Как отображать пользователя в выпадающем списке
        authorComboBox.setCellFactory(param -> new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.getFullName()); // !!
//                if (empty || user == null) {
//                    setText(null);
//                } else {
//                    setText(user.getFullName());
//                }
            }
        });

        // Что показывать на кнопке, когда элемент выбран
        authorComboBox.setButtonCell(new ListCell<User>() {
            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                setText(empty || user == null ? null : user.getFullName());
            }
        });

        // При изменении типа показываем/скрываем дополнительные поля
        typeComboBox.setOnAction(e -> updateFieldsVisibility());

        // Принудительно перерисовываем при каждом изменении значения
        authorComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                authorComboBox.setButtonCell(new ListCell<User>() {
                    @Override
                    protected void updateItem(User user, boolean empty) {
                        super.updateItem(user, empty);
                        setText(empty || user == null ? null : user.getFullName());
                    }
                });
            }
        });

    }

    private void updateFieldsVisibility() {
        RequestType type = typeComboBox.getValue();

        // Скрываем и очищаем CDEK поля, если сейчас не CDEK
        boolean isCdek = (type == RequestType.CDEK);
        cdekFields.setManaged(isCdek);
        cdekFields.setVisible(isCdek);
        if (!isCdek) {
            recipientField.clear();
            cdekAddressField.clear();
        }

        // Скрываем и очищаем PODOLSK поля, если сейчас не PODOLSK
        boolean isPodolsk = (type == RequestType.PODOLSK);
        podolskFields.setManaged(isPodolsk);
        podolskFields.setVisible(isPodolsk);
        if (!isPodolsk) {
            deliveryAddressField.clear();
        }
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;

        // Сначала прячем оба контейнера
        authorTextContainer.setManaged(false);
        authorTextContainer.setVisible(false);
        authorComboContainer.setManaged(false);
        authorComboContainer.setVisible(false);

        if (user.getRole() == Role.REQUEST_ADMIN) {
            // Для заявочного админа - просто текст
            authorLabel.setText(user.getFullName());
            authorTextContainer.setManaged(true);
            authorTextContainer.setVisible(true);
        }
        else if (user.getRole() == Role.DUTY_ADMIN) {
            // Для дежурного админа - выбор из списка
            List<User> admins = requestDao.findAllRequestAdmins();
            authorComboBox.setItems(FXCollections.observableArrayList(admins));
            authorComboBox.setValue(null);
            authorComboBox.setPromptText("Выберите автора");

            authorComboContainer.setManaged(true);
            authorComboContainer.setVisible(true);
        }
        else {
            // Для волонтера - тоже текст (если вообще могут создавать)
            authorLabel.setText(user.getFullName());
            authorTextContainer.setManaged(true);
            authorTextContainer.setVisible(true);
        }
    }
    private User getSelectedAuthor() {
        if (currentUser.getRole() == Role.DUTY_ADMIN) {
            return authorComboBox.getValue();
        } else {
            return currentUser;
        }
    }

    public void setEditingRequest(BaseRequest request) {
        this.editingRequest = request;
        if (request != null) {
            // Общие поля
            numberField.setText(request.getRequestNumber());
            commentField.setText(request.getComment());
            statusComboBox.setValue(request.getStatus());

            // Очищаем старые предметы
            itemData.clear();

            // Загружаем предметы из заявки
            for (RequestItem ri : request.getRequestItems()) {
                itemData.add(ri);
            }

            // Определяем тип и заполняем специфичные поля
            if (request instanceof CdekRequest) {
                typeComboBox.setValue(RequestType.CDEK);
                CdekRequest cdek = (CdekRequest) request;

                String fullRecipient = cdek.getRecipientName() + " " + cdek.getRecipientPhone();
                recipientField.setText(fullRecipient.trim());
                cdekAddressField.setText(cdek.getCdekAddress());
            }
            else if (request instanceof PodolskRequest) {
                typeComboBox.setValue(RequestType.PODOLSK);
                PodolskRequest pod = (PodolskRequest) request;
                deliveryAddressField.setText(pod.getDeliveryAddress());
            }
            else {
                typeComboBox.setValue(RequestType.PICKUP);
            }

            // ВАЖНО: для дежурного админа устанавливаем автора из заявки
            if (currentUser != null && currentUser.getRole() == Role.DUTY_ADMIN) {
                authorComboBox.setValue(request.getCreatedBy());
                // Принудительно обновляем отображение
                authorComboBox.setButtonCell(new ListCell<User>() {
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
            }

            updateFieldsVisibility();
        }
    }

    public BaseRequest getNewRequest() {
        RequestType type = typeComboBox.getValue();
        String number = numberField.getText().trim();
        String comment = commentField.getText().trim();
        RequestStatus status = statusComboBox.getValue();

        User selectedAuthor;
        if (currentUser.getRole() == Role.DUTY_ADMIN) {
            selectedAuthor = authorComboBox.getValue();
            if (selectedAuthor == null) {
                showAlert("Ошибка", "Выберите автора заявки");
                return null;
            }
        } else {
            selectedAuthor = currentUser; // для всех остальных автор = текущий пользователь
        }

        // Получаем выбранного автора
//        User selectedAuthor = authorComboBox.getValue();

        if (selectedAuthor == null) {
            showAlert("Ошибка", "Выберите автора заявки");
            return null;
        }

        if (number.isEmpty() || status == null || type == null) {
            showAlert("Ошибка", "Заполните обязательные поля");
            return null;
        }

        if (itemData.isEmpty()) {
            showAlert("Ошибка", "Добавьте хотя бы один предмет");
            return null;
        }

        BaseRequest request;
        try {
            switch (type) {
                case CDEK:
                    String recipient = recipientField.getText().trim();
                    // Здесь нужно разделить на ФИО и телефон (проще всего хранить как одну строку)
                    // Но если конструктор требует раздельно, придется парсить
                    request = new CdekRequest(
                            number, comment, status, selectedAuthor,
                            recipient,  // вместо recipientName + recipientPhone
                            "",         // телефон пустой или тоже в recipient
                            cdekAddressField.getText().trim()
                    );
                    break;
                case PODOLSK:
                    request = new PodolskRequest(
                            number, comment, status, selectedAuthor,
                            deliveryAddressField.getText().trim()
                            //                        courierNameField.getText().trim()
                    );
                    break;
                default: // PICKUP
                    request = new PickupRequest(
                            number, comment, status, selectedAuthor
                    );
                    break;
            }
        }
        catch (Exception e) {
        e.printStackTrace();
        showAlert("Ошибка", "Не удалось создать заявку: " + e.getMessage());
        return null;
        }


        // Добавляем все предметы из таблицы к заявке
        for (RequestItem ri : itemData) {
            request.addItem(ri.getItem(), ri.getQuantity());
        }

        return request;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void initializeItems() {
        // Загружаем предметы в комбобокс
        itemComboBox.setItems(FXCollections.observableArrayList(requestDao.findAllItems()));

        // Как отображать предмет в выпадающем списке
        itemComboBox.setCellFactory(param -> new ListCell<Item>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });

        // Что показывать на кнопке комбобокса
        itemComboBox.setButtonCell(new ListCell<Item>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        // Настройка колонок таблицы предметов
        itemNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getItem().getName()));

        itemQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        // Уменьшаем высоту строк
        itemsTable.setFixedCellSize(25);  // 25 пикселей вместо стандартных

//        itemDescriptionColumn.setCellValueFactory(cellData -> {
//            String desc = cellData.getValue().getCustomDescription();
//            return new SimpleStringProperty(desc != null ? desc : "");
//        });

        // Кнопка удаления предмета из таблицы
        itemActionColumn.setCellFactory(param -> new TableCell<RequestItem, Void>() {
            private final Button deleteButton = new Button("✖");
            {
                deleteButton.setOnAction(event -> {
                    RequestItem item = getTableView().getItems().get(getIndex());
                    itemData.remove(item);
                });
                deleteButton.setStyle("-fx-background-color: transparent; -fx-text-fill: red;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });

        // Привязываем данные к таблице
        itemsTable.setItems(itemData);

        // Обработчик кнопки добавления предмета
        addItemButton.setOnAction(e -> addItem());
    }

    private void addItem() {
        Item selectedItem = itemComboBox.getValue();
        String quantityText = quantityField.getText().trim();

        if (selectedItem == null) {
            showAlert("Ошибка", "Выберите предмет");
            return;
        }

        if (quantityText.isEmpty()) {
            showAlert("Ошибка", "Введите количество");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                showAlert("Ошибка", "Количество должно быть больше 0");
                return;
            }

            // Проверяем, нет ли уже такого предмета в списке
            boolean exists = itemData.stream()
                    .anyMatch(ri -> ri.getItem().getId().equals(selectedItem.getId()));

            if (exists) {
                showAlert("Ошибка", "Этот предмет уже добавлен");
                return;
            }

            // Создаем временный RequestItem (без привязки к заявке)
            RequestItem requestItem = new RequestItem(null, selectedItem, quantity);
            itemData.add(requestItem);

            // Очищаем поля
            itemComboBox.setValue(null);
            quantityField.clear();

        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Количество должно быть числом");
        }
    }

    public void updateRequest(BaseRequest requestToUpdate) {
        if (requestToUpdate == null) return;

        // Общие поля
        requestToUpdate.setRequestNumber(numberField.getText().trim());
        requestToUpdate.setComment(commentField.getText().trim());
        requestToUpdate.setStatus(statusComboBox.getValue());

        // Очищаем старые предметы и добавляем новые из формы
        requestToUpdate.getRequestItems().clear();
        for (RequestItem ri : itemData) {
            requestToUpdate.addItem(ri.getItem(), ri.getQuantity());
        }

        // Обновляем специфичные поля в зависимости от типа
        RequestType type = typeComboBox.getValue();

        if (type == RequestType.CDEK && requestToUpdate instanceof CdekRequest) {
            CdekRequest cdek = (CdekRequest) requestToUpdate;
            String recipient = recipientField.getText().trim();

            // Здесь нужно решить, как хранить получателя
            // Вариант А: объединить в одно поле
            cdek.setRecipientName(recipient);
            cdek.setRecipientPhone("");  // или тоже в recipient, если нужно

            cdek.setCdekAddress(cdekAddressField.getText().trim());
        }
        else if (type == RequestType.PODOLSK && requestToUpdate instanceof PodolskRequest) {
            PodolskRequest pod = (PodolskRequest) requestToUpdate;
            pod.setDeliveryAddress(deliveryAddressField.getText().trim());
        }
        // для PICKUP ничего специфичного не обновляем
    }

    public BaseRequest createUpdatedRequest(BaseRequest oldRequest) {
        RequestType newType = typeComboBox.getValue();
        String number = numberField.getText().trim();
        String comment = commentField.getText().trim();
        RequestStatus status = statusComboBox.getValue();
        User author = getSelectedAuthor(); // метод получения автора

        BaseRequest newRequest;

        // Создаем объект правильного типа
        switch (newType) {
            case CDEK:
                newRequest = new CdekRequest(
                        number, comment, status, author,
                        recipientField.getText().trim(),
                        "",  // телефон
                        cdekAddressField.getText().trim()
                );
                break;
            case PODOLSK:
                newRequest = new PodolskRequest(
                        number, comment, status, author,
                        deliveryAddressField.getText().trim()
                );
                break;
            default:
                newRequest = new PickupRequest(
                        number, comment, status, author
                );
                break;
        }

        // Копируем ID из старой заявки
        newRequest.setId(oldRequest.getId());
        newRequest.setCreatedAt(oldRequest.getCreatedAt());  // вернуть старую дату

        // Копируем предметы
        for (RequestItem ri : itemData) {
            newRequest.addItem(ri.getItem(), ri.getQuantity());
        }

        return newRequest;
    }

    public void setViewOnlyMode(boolean viewOnly) {
        if (viewOnly) {
            setupCheckColumn();
            // Текстовые поля — просто нередактируемые
            numberField.setEditable(false);
            commentField.setEditable(false);
            recipientField.setEditable(false);
            cdekAddressField.setEditable(false);
            deliveryAddressField.setEditable(false);
            quantityField.setEditable(false);


            // Комбобоксы — отключаем полностью (будут серыми)
            typeComboBox.setDisable(true);
            statusComboBox.setDisable(true);
            itemComboBox.setDisable(true);
            authorComboBox.setDisable(true);

            // Кнопку добавления предмета прячем
            addItemButton.setDisable(true);
            addItemButton.setVisible(false);

            // Таблицу предметов только для чтения
            itemsTable.setEditable(false);
        } else {
            // Возвращаем обычный режим
            setupDeleteColumn();
            numberField.setEditable(true);
            commentField.setEditable(true);
            recipientField.setEditable(true);
            cdekAddressField.setEditable(true);
            deliveryAddressField.setEditable(true);
            quantityField.setEditable(true);

            typeComboBox.setDisable(false);
            statusComboBox.setDisable(false);
            itemComboBox.setDisable(false);
            authorComboBox.setDisable(false);

            addItemButton.setDisable(false);
            addItemButton.setVisible(true);

            itemsTable.setEditable(true);
        }
    }

    private void setupDeleteColumn() {
        itemActionColumn.setCellFactory(param -> new TableCell<RequestItem, Void>() {
            private final Button deleteButton = new Button("✖");
            {
                deleteButton.setOnAction(event -> {
                    RequestItem item = getTableView().getItems().get(getIndex());
                    itemData.remove(item);
                });
                deleteButton.setStyle("-fx-background-color: transparent; -fx-text-fill: red;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
    }

    private void setupCheckColumn() {
        itemActionColumn.setCellFactory(param -> new TableCell<RequestItem, Void>() {
            private final CheckBox checkBox = new CheckBox();

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    RequestItem requestItem = getTableView().getItems().get(getIndex());

                    // Начальное состояние: отмечено только если статус COMPLETED
                    boolean isCompleted = (editingRequest != null &&
                            editingRequest.getStatus() == RequestStatus.COMPLETED);
                    checkBox.setSelected(isCompleted);

                    // Кликабельность всегда
                    checkBox.setDisable(false);

                    // Обновляем состояние при клике
                    checkBox.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        System.out.println(requestItem.getItem().getName() + ": " + isNowSelected);
                    });

                    setGraphic(checkBox);
                }
            }
        });
    }





}