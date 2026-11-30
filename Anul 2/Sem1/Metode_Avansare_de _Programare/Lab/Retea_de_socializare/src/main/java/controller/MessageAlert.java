package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

/**
 * Helper methods for the message windows: information, error and confirmation.
 */
public final class MessageAlert {

    private MessageAlert() {
    }

    /**
     * shows a message window and waits until it is closed
     *
     * @param owner  - the window over which the message is shown (may be null)
     * @param type   - the type of the message (INFORMATION, ERROR, ...)
     * @param header - the title of the message
     * @param text   - the text of the message
     */
    public static void showMessage(Stage owner, Alert.AlertType type, String header, String text) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Message");
        alert.setHeaderText(header);
        alert.setContentText(text);
        alert.showAndWait();
    }

    /**
     * shows an error message (no stack trace, only the specific message)
     *
     * @param owner - the window over which the message is shown (may be null)
     * @param text  - the error message
     */
    public static void showErrorMessage(Stage owner, String text) {
        showMessage(owner, Alert.AlertType.ERROR, "Error", text);
    }

    /**
     * asks the user to confirm an action
     *
     * @param owner  - the window over which the question is shown
     * @param header - the question
     * @param text   - details about the action
     * @return true if the user pressed OK
     */
    public static boolean confirm(Stage owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle("Confirm");
        alert.setHeaderText(header);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }
}