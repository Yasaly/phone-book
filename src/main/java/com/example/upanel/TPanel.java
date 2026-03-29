package com.example.upanel;

import com.example.uabout.TAboutBox;
import com.example.ucontrol.TControl;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public final class TPanel extends Application {
    private final TControl ctrl = new TControl();

    private ListView<String> listView;
    private TextField nameField;
    private TextField numberField;
    private TextField searchField;

    private Stage stage;

    public void formCreate(Object sender) {
        updateList();
    }

    public void updateList() {
        listView.getItems().clear();
        for (int i = 0; i < ctrl.recordsInBook(); i++) {
            listView.getItems().add((i + 1) + ". " + ctrl.readRecord(i));
        }
    }

    public void bookDblClick(Object sender) {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx >= 0) {
            ctrl.deleteSelectedRecord(idx);
            updateList();
        }
    }

    public void buttonClick(Object sender) {
        if (!(sender instanceof Button b)) return;
        String a = b.getId();
        if (a == null) return;

        switch (a) {
            case "open" -> loadFromFile();
            case "save" -> saveToFile();
            case "add" -> addRecord();
            case "edit" -> editRecord();
            case "clear" -> {
                ctrl.clearBook();
                updateList();
            }
            case "find" -> findRecord();
            case "delIndex" -> deleteByIndex();
            case "delValue" -> deleteByValue();
        }
    }

    private void addRecord() {
        String name = nameField.getText().trim();
        String number = numberField.getText().trim();
        if (name.isEmpty() || number.isEmpty()) return;

        ctrl.addRecord(nameField.getText(), numberField.getText());
        nameField.clear();
        numberField.clear();
        updateList();
    }

    private void editRecord() {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx < 0) return;

        String name = nameField.getText().trim();
        String number = numberField.getText().trim();
        if (name.isEmpty() || number.isEmpty()) return;

        int newIdx = ctrl.editRecord(idx, name, number);
        nameField.clear();
        numberField.clear();
        updateList();
        if (newIdx >= 0) {
            listView.getSelectionModel().select(newIdx);
            listView.scrollTo(newIdx);
        }
    }

    private void findRecord() {
        String key = searchField.getText().trim();
        if (!key.isEmpty()) {
            int idx = ctrl.findRecord(key, "");
            if (idx < 0) idx = ctrl.findRecord("", key);
            if (idx >= 0) {
                listView.getSelectionModel().select(idx);
                listView.scrollTo(idx);
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Не найдено").showAndWait();
            }
        }
    }

    private void deleteByIndex() {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx >= 0) {
            ctrl.deleteSelectedRecord(idx);
            updateList();
        }
    }

    private void deleteByValue() {
        String key = searchField.getText().trim();
        if (!key.isEmpty()) {
            int idx = ctrl.findRecord(key, "");
            if (idx < 0) idx = ctrl.findRecord("", key);
            if (idx >= 0) {
                String n = ctrl.readFieldName(idx);
                String p = ctrl.readFieldNumber(idx);
                ctrl.deleteRecord(n, p);
                updateList();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Не найдено").showAndWait();
            }
        }
    }

    private void saveToFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Сохранить телефонную книгу");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PhoneBook (*.pb)", "*.pb"));
        File f = fc.showSaveDialog(stage);
        if (f == null) return;
        try {
            ctrl.createFile(f.getAbsolutePath());
            ctrl.saveBookToFile();
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private void loadFromFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Открыть телефонную книгу");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PhoneBook (*.pb)", "*.pb"));
        File f = fc.showOpenDialog(stage);
        if (f == null) return;
        try {
            ctrl.createFile(f.getAbsolutePath());
            ctrl.copyBookFromFile();
            updateList();
        } catch (RuntimeException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        listView = new ListView<>();
        nameField = new TextField();
        numberField = new TextField();
        searchField = new TextField();

        nameField.setPromptText("Фамилия/Имя");
        numberField.setPromptText("Телефон");
        searchField.setPromptText("Ключ поиска (имя или номер)");

        Button bOpen = mkButton("open", "Открыть");
        Button bSave = mkButton("save", "Сохранить");
        Button bAdd = mkButton("add", "Добавить");
        Button bEdit = mkButton("edit", "Изменить");
        Button bClear = mkButton("clear", "Очистить");
        Button bFind = mkButton("find", "Найти");
        Button bDelIndex = mkButton("delIndex", "Удалить (индекс)");
        Button bDelValue = mkButton("delValue", "Удалить (значение)");

        listView.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                bookDblClick(listView);
            }
        });

        listView.getSelectionModel().selectedIndexProperty().addListener((obs, oldV, newV) -> {
            int idx = newV == null ? -1 : newV.intValue();
            if (idx < 0 || idx >= ctrl.recordsInBook()) return;
            nameField.setText(ctrl.readFieldName(idx));
            numberField.setText(ctrl.readFieldNumber(idx));
        });

        MenuBar menuBar = new MenuBar();
        Menu helpMenu = new Menu("Справка");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> TAboutBox.show(stage));
        helpMenu.getItems().add(aboutItem);
        menuBar.getMenus().add(helpMenu);

        HBox top = new HBox(8, bOpen, bSave);
        HBox addRow = new HBox(8, nameField, numberField, bAdd, bEdit);
        HBox searchRow = new HBox(8, searchField, bFind, bDelIndex, bDelValue, bClear);

        HBox.setHgrow(nameField, Priority.ALWAYS);
        HBox.setHgrow(numberField, Priority.ALWAYS);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox root = new VBox(10, menuBar, top, addRow, searchRow, listView);
        root.setPadding(new Insets(12));

        primaryStage.setTitle("PTFBook");
        primaryStage.setScene(new Scene(root, 780, 520));
        primaryStage.show();

        formCreate(primaryStage);
    }

    private Button mkButton(String id, String text) {
        Button b = new Button(text);
        b.setId(id);
        b.setOnAction(e -> buttonClick(b));
        return b;
    }
}