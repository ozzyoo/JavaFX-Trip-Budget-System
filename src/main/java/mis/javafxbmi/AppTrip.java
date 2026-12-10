package mis.javafxbmi;

import java.util.Optional;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AppTrip extends Application {

    private Stage stage;
    private final TextField daysField = new TextField();
    private final TextField peopleField = new TextField();
    private final TextField transportField = new TextField();
    private final TextField foodField = new TextField();
    private final RadioButton domesticRadio = new RadioButton("國內旅遊");
    private final RadioButton foreignRadio = new RadioButton("國外旅遊");
    private final CheckBox reserveCheck = new CheckBox("加計 10% 預備金");
    private final CheckBox popupCheck = new CheckBox("計算後跳出結果視窗");
    private final Label averageLabel = new Label("NT$ --");
    private final Label levelLabel = new Label("尚未計算");
    private final TextArea reportArea = new TextArea();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        BorderPane root = new BorderPane();
        root.setTop(new VBox(createMenuBar(), createHeader()));
        root.setLeft(createInputPane());
        root.setCenter(createResultPane());

        Scene scene = new Scene(root, 920, 650);
        scene.getStylesheets().add(getClass().getResource("/css/style_trip.css").toExternalForm());
        stage.setTitle("旅遊分帳與每日預算評估系統");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> {
            event.consume();
            exitApp();
        });
        stage.show();
    }

    private MenuBar createMenuBar() {
        MenuItem clearItem = new MenuItem("清除資料");
        clearItem.setOnAction(event -> clearAll());
        MenuItem exitItem = new MenuItem("離開");
        exitItem.setOnAction(event -> exitApp());
        Menu fileMenu = new Menu("檔案");
        fileMenu.getItems().addAll(clearItem, new SeparatorMenuItem(), exitItem);

        MenuItem standardItem = new MenuItem("預算評估標準");
        standardItem.setOnAction(event -> showStandard());
        Menu helpMenu = new Menu("說明");
        helpMenu.getItems().add(standardItem);

        return new MenuBar(fileMenu, helpMenu);
    }

    private VBox createHeader() {
        Label title = new Label("旅遊分帳與每日預算評估");
        title.setId("titleLabel");
        Label subtitle = new Label("依旅遊天數、人數與地區，快速評估每人每日花費");
        subtitle.setId("subtitleLabel");
        VBox header = new VBox(4, title, subtitle);
        header.setId("header");
        return header;
    }

    private GridPane createInputPane() {
        ToggleGroup tripGroup = new ToggleGroup();
        domesticRadio.setToggleGroup(tripGroup);
        foreignRadio.setToggleGroup(tripGroup);
        domesticRadio.setSelected(true);

        Label inputTitle = new Label("旅遊資料");
        inputTitle.getStyleClass().add("card-title");

        Button calculateButton = new Button("開始試算");
        calculateButton.setId("calculateButton");
        calculateButton.setDefaultButton(true);
        calculateButton.setMaxWidth(Double.MAX_VALUE);
        calculateButton.setOnAction(event -> calculate());

        Button clearButton = new Button("清除資料");
        clearButton.setId("clearButton");
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setOnAction(event -> clearAll());

        GridPane grid = new GridPane();
        grid.getStyleClass().add("card");
        grid.setHgap(10);
        grid.setVgap(14);
        grid.setPrefWidth(340);
        BorderPane.setMargin(grid, new Insets(18, 9, 18, 18));

        ColumnConstraints col0 = new ColumnConstraints(112);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        grid.add(inputTitle, 0, 0, 2, 1);
        grid.add(new Label("旅遊類型"), 0, 1);
        grid.add(new HBox(12, domesticRadio, foreignRadio), 1, 1);
        grid.add(new Label("旅遊天數"), 0, 2);
        grid.add(daysField, 1, 2);
        grid.add(new Label("總人數"), 0, 3);
        grid.add(peopleField, 1, 3);
        grid.add(new Label("交通住宿總額"), 0, 4);
        grid.add(transportField, 1, 4);
        grid.add(new Label("餐飲娛樂總額"), 0, 5);
        grid.add(foodField, 1, 5);
        grid.add(reserveCheck, 0, 6, 2, 1);
        grid.add(popupCheck, 0, 7, 2, 1);
        grid.add(calculateButton, 0, 8, 2, 1);
        grid.add(clearButton, 0, 9, 2, 1);
        return grid;
    }

    private VBox createResultPane() {
        Label resultTitle = new Label("分帳評估結果");
        resultTitle.getStyleClass().add("card-title");

        averageLabel.setId("averageLabel");
        levelLabel.setId("levelLabel");
        HBox scoreBox = new HBox(16, averageLabel, levelLabel);
        scoreBox.setAlignment(Pos.CENTER_LEFT);

        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPromptText("請輸入旅遊資料，再按「開始試算」");
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        Label note = new Label("本系統依預設旅遊消費標準進行估算，實際支出請以個人行程為準。");
        note.setId("noteLabel");

        VBox box = new VBox(12, resultTitle, scoreBox, reportArea, note);
        box.getStyleClass().add("card");
        BorderPane.setMargin(box, new Insets(18, 18, 18, 9));
        return box;
    }

    private void calculate() {
        String daysText = daysField.getText().trim();
        String peopleText = peopleField.getText().trim();
        String transportText = transportField.getText().trim();
        String foodText = foodField.getText().trim();

        if (daysText.isEmpty() || peopleText.isEmpty()
                || transportText.isEmpty() || foodText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "資料未完整", "請填寫所有欄位",
                    "旅遊天數、人數、交通住宿總額及餐飲娛樂總額都不能空白。");
            return;
        }

        int days;
        int people;
        double transport;
        double food;
        try {
            days = Integer.parseInt(daysText);
            people = Integer.parseInt(peopleText);
            transport = Double.parseDouble(transportText);
            food = Double.parseDouble(foodText);
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "輸入錯誤", "資料格式不正確",
                    "天數與人數請輸入整數；費用欄位請輸入數字。\n例如：5、4、18000、12000");
            return;
        }

        if (days <= 0 || people <= 0) {
            showAlert(Alert.AlertType.WARNING, "數值不合理", "天數與人數必須大於 0",
                    "請確認旅遊天數和參與人數皆至少為 1。");
            return;
        }
        if (!(transport >= 0 && food >= 0)) {
            showAlert(Alert.AlertType.WARNING, "數值不合理", "費用不能為負數",
                    "交通住宿與餐飲娛樂總額請輸入 0 或正數。");
            return;
        }

        TripBudget.TripType type = domesticRadio.isSelected()
                ? TripBudget.TripType.DOMESTIC : TripBudget.TripType.FOREIGN;
        TripBudget trip = new TripBudget(type, days, people, transport, food,
                reserveCheck.isSelected());

        averageLabel.setText(String.format("NT$ %,.0f / 人 / 日", trip.getPerPersonDailyAverage()));
        levelLabel.setText(trip.getBudgetLevel());
        reportArea.setText(trip.getReport());

        levelLabel.getStyleClass().removeAll("level-economy", "level-medium", "level-luxury");
        levelLabel.getStyleClass().add(getLevelStyle(trip.getBudgetLevel()));

        if (popupCheck.isSelected()) {
            showAlert(Alert.AlertType.INFORMATION, "試算完成",
                    String.format("每人每日平均：NT$ %,.0f　／　%s",
                            trip.getPerPersonDailyAverage(), trip.getBudgetLevel()),
                    trip.getReport());
        }
    }

    private String getLevelStyle(String level) {
        if ("經濟實惠".equals(level)) {
            return "level-economy";
        }
        if ("適中".equals(level)) {
            return "level-medium";
        }
        return "level-luxury";
    }

    private void showStandard() {
        showAlert(Alert.AlertType.INFORMATION, "預算評估標準", "旅遊地區與每日預算",
                "國內旅遊：\n"
                + "　經濟實惠：每人每日 NT$ 2,500 以下\n"
                + "　適中：每人每日 NT$ 2,501 ～ 4,000\n"
                + "　豪華超支：每人每日 NT$ 4,000 以上\n\n"
                + "國外旅遊：\n"
                + "　經濟實惠：每人每日 NT$ 3,500 以下\n"
                + "　適中：每人每日 NT$ 3,501 ～ 6,000\n"
                + "　豪華超支：每人每日 NT$ 6,000 以上");
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        setupAlert(alert, title, header, content);
        alert.showAndWait();
    }

    private boolean confirm(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        setupAlert(alert, title, header, content);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    private void setupAlert(Alert alert, String title, String header, String content) {
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        DialogPane pane = alert.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/css/style_trip.css").toExternalForm());
        pane.setMinHeight(Region.USE_PREF_SIZE);
    }

    private void clearAll() {
        if (confirm("清除資料", "確定要清除所有資料嗎？", "清除後無法復原。")) {
            daysField.clear();
            peopleField.clear();
            transportField.clear();
            foodField.clear();
            domesticRadio.setSelected(true);
            reserveCheck.setSelected(false);
            popupCheck.setSelected(false);
            averageLabel.setText("NT$ --");
            levelLabel.setText("尚未計算");
            levelLabel.getStyleClass().removeAll("level-economy", "level-medium", "level-luxury");
            reportArea.clear();
            daysField.requestFocus();
        }
    }

    private void exitApp() {
        if (confirm("離開程式", "確定要離開嗎？", "按「確定」關閉程式。")) {
            stage.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
