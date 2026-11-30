package app;

import controller.MainController;
import controller.MessageAlert;
import exceptions.ConfigurationException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.FriendRequest;
import model.Friendship;
import model.Tuple;
import model.User;
import repository.Repository;
import repository.factory.RepositoryFactory;
import service.FriendRequestService;
import service.FriendshipService;
import service.UserService;
import validators.FriendRequestValidator;
import validators.FriendshipValidator;
import validators.UserValidator;
import validators.Validator;

import java.io.IOException;

/**
 * Entry point of the JavaFX application: builds the repositories (through the factory)
 * and the services, then gives the services to the controller of the main window.
 */
public class StartApplication extends Application {

    /**
     * @param stage - the main window, created by JavaFX
     * @throws IOException if the FXML file of the main window cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        try {
            RepositoryFactory factory = new RepositoryFactory();

            int maxNameLength = 50;
            Validator<User> nameLengthRule = u -> {
                if (u.getFirstName().length() > maxNameLength || u.getLastName().length() > maxNameLength) {
                    throw new ValidationException("first name and last name must have at most "
                            + maxNameLength + " characters");
                }
            };
            Validator<User> userValidator = new UserValidator().andThen(nameLengthRule);

            Repository<Long, User> userRepository = factory.createUserRepository(userValidator);
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository =
                    factory.createFriendshipRepository(new FriendshipValidator());
            Repository<Long, FriendRequest> requestRepository =
                    factory.createFriendRequestRepository(new FriendRequestValidator());

            UserService userService = new UserService(userRepository, friendshipRepository);
            FriendshipService friendshipService = new FriendshipService(userRepository, friendshipRepository);
            FriendRequestService requestService =
                    new FriendRequestService(userRepository, friendshipRepository, requestRepository);

            FXMLLoader loader = new FXMLLoader(
                    StartApplication.class.getClassLoader().getResource("views/main-view.fxml"));            Scene scene = new Scene(loader.load());
            MainController controller = loader.getController();
            controller.setServices(userService, friendshipService, requestService, factory.getPageSize());

            stage.setTitle("Social Network (" + factory.getType() + ")");
            stage.setScene(scene);
            stage.show();
        } catch (ConfigurationException e) {
            MessageAlert.showErrorMessage(null, "Configuration error: " + e.getMessage());
            Platform.exit();
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(null, "Cannot start the application: " + e.getMessage());
            Platform.exit();
        }
    }

    /**
     * @param args - the command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}