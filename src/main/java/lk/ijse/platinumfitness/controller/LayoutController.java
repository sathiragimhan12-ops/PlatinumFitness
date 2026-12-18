
package lk.ijse.platinumfitness.controller;

import java.net.URL;
import java.util.ResourceBundle;
import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LayoutController implements Initializable {

    @FXML
    private BorderPane root;

    @FXML
    private VBox sidebar;

    @FXML
    private VBox membersCard;

    @FXML
    private VBox activeCard;

    @FXML
    private VBox attendanceCard;

    @FXML
    private VBox revenueCard;

    @FXML
    private Label totalMembersLabel;

    @FXML
    private Label activeMembersLabel;

    @FXML
    private Label attendanceLabel;

    @FXML
    private Label revenueLabel;

    private Node dashboardView;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        dashboardView = root.getCenter();

        root.setBackground(background("#111827"));
        sidebar.setBackground(background("#1F2937"));

        styleCard(membersCard);
        styleCard(activeCard);
        styleCard(attendanceCard);
        styleCard(revenueCard);

        applyTheme(root);

        styleValue(totalMembersLabel);
        styleValue(activeMembersLabel);
        styleValue(attendanceLabel);
        styleValue(revenueLabel);
    }

    private Background background(String color) {
        return new Background(
            new BackgroundFill(
                Color.web(color),
                CornerRadii.EMPTY,
                javafx.geometry.Insets.EMPTY
            )
        );
    }

    private void styleCard(VBox card) {
        card.setBackground(
            new Background(
                new BackgroundFill(
                    Color.web("#1F2937"),
                    new CornerRadii(12),
                    javafx.geometry.Insets.EMPTY
                )
            )
        );

        card.setPrefHeight(130);
    }

    private void styleValue(Label label) {
        label.setTextFill(Color.web("#F59E0B"));
        label.setFont(Font.font("Arial", 28));
    }

    private void applyTheme(Node node) {

        if (node instanceof Label) {
            Label label = (Label) node;
            label.setTextFill(Color.WHITE);
        }

        if (node instanceof Button) {
            Button button = (Button) node;

            button.setTextFill(Color.WHITE);
            button.setFont(Font.font("Arial", 14));

            button.setBackground(
                new Background(
                    new BackgroundFill(
                        Color.web("#374151"),
                        new CornerRadii(8),
                        javafx.geometry.Insets.EMPTY
                    )
                )
            );

            button.setPrefHeight(40);
        }

        if (node instanceof Parent) {
            Parent parent = (Parent) node;

            for (Node child : parent.getChildrenUnmodifiable()) {
                applyTheme(child);
            }
        }
    }

    @FXML
    private void clickMemberBtn(ActionEvent event) {
        try {
            Parent memberView = FXMLLoader.load(
                getClass().getResource("/views/Member.fxml")
            );

            root.setCenter(memberView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickTrainerBtn(ActionEvent event) {
        try {
            Parent trainerView = FXMLLoader.load(
                getClass().getResource("/views/Trainer.fxml")
            );

            root.setCenter(trainerView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickMembershipPlansBtn(ActionEvent event) {
        try {
            Parent planView = FXMLLoader.load(
                getClass().getResource("/views/MembershipPlan.fxml")
            );

            root.setCenter(planView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickRegistrationBtn(ActionEvent event) {
        try {
            Parent registrationView = FXMLLoader.load(
                getClass().getResource("/views/Registration.fxml")
            );

            root.setCenter(registrationView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickPaymentsBtn(ActionEvent event) {
        try {
            Parent paymentView = FXMLLoader.load(
                getClass().getResource("/views/Payments.fxml")
            );

            root.setCenter(paymentView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickAttendanceBtn(ActionEvent event) {
        try {
            Parent attendanceView = FXMLLoader.load(
                getClass().getResource("/views/Attendance.fxml")
            );

            root.setCenter(attendanceView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickReportsBtn(ActionEvent event) {
        try {
            Parent reportsView = FXMLLoader.load(
                getClass().getResource("/views/Reports.fxml")
            );

            root.setCenter(reportsView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clickUsersBtn(ActionEvent event) {
        try {
            Parent usersView = FXMLLoader.load(
                getClass().getResource("/views/Users.fxml")
            );

            root.setCenter(usersView);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // DASHBOARD BUTTON

    @FXML
    private void clickDashboardBtn(ActionEvent event) {

        if (dashboardView != null) {
            root.setCenter(dashboardView);
        }
    }

    // LOGOUT BUTTON

    @FXML
    private void clickLogoutBtn(ActionEvent event) {

        try {

            Parent loginView = FXMLLoader.load(
                getClass().getResource("/views/Login.fxml")
            );

            Scene loginScene = new Scene(loginView);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(loginScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
