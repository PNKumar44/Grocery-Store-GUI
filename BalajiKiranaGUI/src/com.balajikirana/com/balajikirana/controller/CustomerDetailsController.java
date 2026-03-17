package com.balajikirana.controller;

import com.balajikirana.model.CustomerInfo;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CustomerDetailsController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField phoneField;

    private Stage dialogStage;
    private CustomerInfo customerInfo;
    private boolean okClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public CustomerInfo getCustomerInfo() {
        return new CustomerInfo(nameField.getText(), phoneField.getText());
    }

    @FXML
    private void handleOk() {
        okClicked = true;
        dialogStage.close();
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}

