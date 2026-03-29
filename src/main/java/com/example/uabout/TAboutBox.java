package com.example.uabout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class TAboutBox {
    private TAboutBox() {
    }

    public static void show(Stage owner) {
        Stage s = new Stage();
        s.initOwner(owner);
        s.initModality(Modality.WINDOW_MODAL);
        s.setTitle("Справка");

        Label title = new Label("Телефонная книга PTFBook");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label text = new Label(
                "Функции:\n" +
                        "• Добавление, поиск и удаление абонентов\n" +
                        "• Открытие и сохранение книги в файл *.pb\n" +
                        "• Очистка списка\n\n" +
                        "Двойной клик по записи удаляет её."
        );
        text.setWrapText(true);

        Button ok = new Button("OK");
        ok.setOnAction(e -> s.close());

        VBox root = new VBox(12, title, text, ok);
        root.setPadding(new Insets(14));
        root.setAlignment(Pos.TOP_LEFT);

        VBox.setMargin(ok, new Insets(8, 0, 0, 0));

        s.setScene(new Scene(root, 420, 240));
        s.setResizable(false);
        s.showAndWait();
    }
}