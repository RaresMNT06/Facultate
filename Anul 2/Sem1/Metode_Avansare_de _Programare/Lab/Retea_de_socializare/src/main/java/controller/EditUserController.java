package controller;

import exceptions.DuplicateEntityException;
import exceptions.EntityNotFoundException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import service.UserService;

/**
 * The form used both for adding (user == null) and for editing a user,
 * like EditMessageTaskController from the seminar.
 */
public class EditUserController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    private UserService service;
    private Stage dialogStage;
    private User user;                  // null = adaugare, altfel = editare

    /**
     * receives the service, its own window and the user to edit (null for add)
     *
     * @param service     - the user service
     * @param dialogStage - the window of the form (closed after saving)
     * @param user        - the selected user (edit mode) or null (add mode)
     */
    public void setService(UserService service, Stage dialogStage, User user) {
        this.service = service;
        this.dialogStage = dialogStage;
        this.user = user;
        if (user != null) {                                 // editare: campurile vin completate
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
            emailField.setText(user.getEmail());
            passwordField.setText(user.getPassword());
        }
    }

    @FXML
    private void onSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        try {
            User saved = user == null
                    ? service.addUser(firstName, lastName, email, password)
                    : service.updateUser(user.getId(), firstName, lastName, email, password);
            MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION,
                    user == null ? "User added" : "User updated",
                    saved.getFirstName() + " " + saved.getLastName() + " (id " + saved.getId() + ")");
            dialogStage.close();
        } catch (ValidationException e) {
            MessageAlert.showErrorMessage(dialogStage, "Invalid user: " + e.getMessage());
        } catch (EntityNotFoundException | DuplicateEntityException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(dialogStage, "Storage error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        dialogStage.close();
    }
}