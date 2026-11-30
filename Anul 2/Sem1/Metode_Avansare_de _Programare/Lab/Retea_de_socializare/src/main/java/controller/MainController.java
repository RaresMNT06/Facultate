package controller;

import dto.FriendRequestDTO;
import exceptions.DuplicateEntityException;
import exceptions.EntityNotFoundException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.FriendRequestStatus;
import model.User;
import service.FriendRequestService;
import service.FriendshipService;
import service.UserService;
import util.events.ChangeEventType;
import util.events.EntityChangeEvent;
import util.observer.Observer;
import util.paging.Page;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller of the main window: the users (paged, add / edit / delete) and, for the selected
 * (current) user, his friends (paged) and his received friend requests.
 * It observes the services and reloads the lists after every change.
 */
public class MainController implements Observer<EntityChangeEvent> {

    // ---------- utilizatori ----------
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private Button usersPreviousButton;
    @FXML private Button usersNextButton;
    @FXML private Label usersPageLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    // ---------- utilizatorul curent ----------
    @FXML private VBox currentUserPane;
    @FXML private Label currentUserLabel;
    @FXML private TableView<User> friendsTable;
    @FXML private TableColumn<User, String> friendFirstNameColumn;
    @FXML private TableColumn<User, String> friendLastNameColumn;
    @FXML private TableColumn<User, String> friendEmailColumn;
    @FXML private Button friendsPreviousButton;
    @FXML private Button friendsNextButton;
    @FXML private Label friendsPageLabel;
    @FXML private TableView<FriendRequestDTO> requestsTable;
    @FXML private TableColumn<FriendRequestDTO, String> requestFromColumn;
    @FXML private TableColumn<FriendRequestDTO, String> requestDateColumn;
    @FXML private TableColumn<FriendRequestDTO, FriendRequestStatus> requestStatusColumn;
    @FXML private Button acceptButton;
    @FXML private Button rejectButton;
    @FXML private ComboBox<User> receiverBox;
    @FXML private Button sendButton;

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();
    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<FriendRequestDTO> requestsModel = FXCollections.observableArrayList();

    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService requestService;
    private int pageSize;

    private int usersPage = 0;
    private int friendsPage = 0;
    private User currentUser;                               // userul selectat in tabel

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        usersTable.setItems(usersModel);

        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        friendsTable.setItems(friendsModel);

        requestFromColumn.setCellValueFactory(new PropertyValueFactory<>("fromName"));
        requestDateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        requestStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestsTable.setItems(requestsModel);

        // Edit / Delete active doar cand e selectat un user
        var noUserSelected = usersTable.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(noUserSelected);
        deleteButton.disableProperty().bind(noUserSelected);

        // Accept / Reject active doar pe o cerere PENDING
        BooleanBinding noPendingSelected = Bindings.createBooleanBinding(() -> {
            FriendRequestDTO selected = requestsTable.getSelectionModel().getSelectedItem();
            return selected == null || selected.getStatus() != FriendRequestStatus.PENDING;
        }, requestsTable.getSelectionModel().selectedItemProperty());
        acceptButton.disableProperty().bind(noPendingSelected);
        rejectButton.disableProperty().bind(noPendingSelected);

        sendButton.disableProperty().bind(receiverBox.valueProperty().isNull());

        // userul selectat in tabel devine userul curent
        usersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldUser, newUser) -> {
            if (newUser != null && (currentUser == null || !newUser.getId().equals(currentUser.getId()))) {
                currentUser = newUser;
                friendsPage = 0;
                loadCurrentUser();
            }
        });
    }

    /**
     * receives the services (from StartApplication) and registers this controller as their observer
     *
     * @param userService       - the user service
     * @param friendshipService - the friendship service
     * @param requestService    - the friend request service
     * @param pageSize          - the number of elements on a page (page.size from config.properties)
     */
    public void setServices(UserService userService, FriendshipService friendshipService,
                            FriendRequestService requestService, int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.requestService = requestService;
        this.pageSize = pageSize;
        userService.addObserver(this);
        friendshipService.addObserver(this);
        requestService.addObserver(this);
        loadUsersPage();
        loadCurrentUser();
    }

    /**
     * called by a service after a change: the lists are reloaded
     *
     * @param event - what changed
     */
    @Override
    public void update(EntityChangeEvent event) {
        if (event.getData() instanceof User user && currentUser != null && user.getId().equals(currentUser.getId())) {
            currentUser = event.getType() == ChangeEventType.DELETE ? null : user;   // userul curent s-a schimbat
        }
        loadUsersPage();
        loadCurrentUser();
    }

    // ================= utilizatori =================

    private void loadUsersPage() {
        runSafely(() -> {
            Page<User> page = userService.getUsersOnPage(usersPage, pageSize);
            int totalPages = page.getTotalPages(pageSize);
            if (usersPage >= totalPages) {                  // ex. s-a sters ultimul user de pe ultima pagina
                usersPage = totalPages - 1;
                page = userService.getUsersOnPage(usersPage, pageSize);
            }
            usersModel.setAll(toList(page.getElementsOnPage()));
            usersPageLabel.setText("Page " + (usersPage + 1) + " / " + totalPages);
            usersPreviousButton.setDisable(usersPage == 0);
            usersNextButton.setDisable(usersPage == totalPages - 1);
            if (currentUser != null) {                      // userul curent ramane selectat, daca e pe pagina
                usersModel.stream()
                        .filter(u -> u.getId().equals(currentUser.getId()))
                        .findFirst()
                        .ifPresent(u -> usersTable.getSelectionModel().select(u));
            }
        });
    }

    @FXML
    private void onUsersPrevious() {
        usersPage--;
        loadUsersPage();
    }

    @FXML
    private void onUsersNext() {
        usersPage++;
        loadUsersPage();
    }

    @FXML
    private void onAdd() {
        openUserForm(null, "Add user");
    }

    @FXML
    private void onEdit() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openUserForm(selected, "Edit user");
        }
    }

    @FXML
    private void onDelete() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (!MessageAlert.confirm(owner(), "Delete user",
                "Delete " + selected.getFirstName() + " " + selected.getLastName() + " (id " + selected.getId() + ")?")) {
            return;
        }
        runSafely(() -> {
            userService.removeUser(selected.getId());       // notifica -> update() reincarca tabelul
            MessageAlert.showMessage(owner(), Alert.AlertType.INFORMATION, "User deleted",
                    selected.getFirstName() + " " + selected.getLastName() + " was deleted.");
        });
    }

    /**
     * opens the add / edit form in a separate window
     *
     * @param user  - the user to edit or null to add a new one
     * @param title - the title of the window
     */
    /**
     * opens the add / edit form in a separate window
     *
     * @param user  - the user to edit or null to add a new one
     * @param title - the title of the window
     */
    private void openUserForm(User user, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainController.class.getClassLoader().getResource("views/edit-user-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            dialog.setTitle(title);
            dialog.initOwner(owner());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setResizable(false);
            EditUserController controller = loader.getController();
            controller.setService(userService, dialog, user);
            dialog.showAndWait();                           // tabelul se reincarca prin Observer
        } catch (IOException e) {
            MessageAlert.showErrorMessage(owner(), "Cannot open the form: " + e.getMessage());
        }
    }

    // ================= utilizatorul curent =================

    private void loadCurrentUser() {
        currentUserPane.setDisable(currentUser == null);
        if (currentUser == null) {
            currentUserLabel.setText("Select a user in the table");
            friendsModel.clear();
            requestsModel.clear();
            receiverBox.getItems().clear();
            friendsPageLabel.setText("");
            return;
        }
        currentUserLabel.setText("Current user: " + currentUser.getFirstName() + " "
                + currentUser.getLastName() + " (id " + currentUser.getId() + ")");
        loadFriendsPage();
        runSafely(() -> {
            requestsModel.setAll(requestService.getReceivedRequests(currentUser.getId()));
            receiverBox.getItems().setAll(userService.getAllUsers().stream()
                    .filter(u -> !u.getId().equals(currentUser.getId()))      // nu iti trimiti cerere tie
                    .toList());
        });
    }

    private void loadFriendsPage() {
        runSafely(() -> {
            Page<User> page = friendshipService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
            int totalPages = page.getTotalPages(pageSize);
            if (friendsPage >= totalPages) {
                friendsPage = totalPages - 1;
                page = friendshipService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
            }
            friendsModel.setAll(toList(page.getElementsOnPage()));
            friendsPageLabel.setText("Page " + (friendsPage + 1) + " / " + totalPages);
            friendsPreviousButton.setDisable(friendsPage == 0);
            friendsNextButton.setDisable(friendsPage == totalPages - 1);
        });
    }

    @FXML
    private void onFriendsPrevious() {
        friendsPage--;
        loadFriendsPage();
    }

    @FXML
    private void onFriendsNext() {
        friendsPage++;
        loadFriendsPage();
    }

    @FXML
    private void onSendRequest() {
        User receiver = receiverBox.getValue();
        if (currentUser == null || receiver == null) {
            return;
        }
        runSafely(() -> {
            requestService.sendRequest(currentUser.getId(), receiver.getId());
            MessageAlert.showMessage(owner(), Alert.AlertType.INFORMATION, "Request sent",
                    "Friend request sent to " + receiver.getFirstName() + " " + receiver.getLastName() + ".");
        });
    }

    @FXML
    private void onAccept() {
        respond(true);
    }

    @FXML
    private void onReject() {
        respond(false);
    }

    /**
     * the current user answers the selected request
     *
     * @param approve - true to accept, false to reject
     */
    private void respond(boolean approve) {
        FriendRequestDTO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (currentUser == null || selected == null) {
            return;
        }
        runSafely(() -> {
            requestService.respond(selected.getId(), currentUser.getId(), approve);
            MessageAlert.showMessage(owner(), Alert.AlertType.INFORMATION,
                    approve ? "Request accepted" : "Request rejected",
                    approve ? "You and " + selected.getFromName() + " are now friends."
                            : "The request from " + selected.getFromName() + " was rejected.");
        });
    }

    // ================= ajutatoare =================

    /**
     * runs an action and shows a specific message for the expected exceptions
     * (no stack trace, no empty catch, no catch (Exception e))
     *
     * @param action - the action to run
     */
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (ValidationException e) {
            MessageAlert.showErrorMessage(owner(), "Invalid data: " + e.getMessage());
        } catch (EntityNotFoundException | DuplicateEntityException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(owner(), e.getMessage());
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(owner(), "Storage error: " + e.getMessage());
        }
    }

    private Stage owner() {
        return usersTable.getScene() == null ? null : (Stage) usersTable.getScene().getWindow();
    }

    private static <E> List<E> toList(Iterable<E> elements) {
        List<E> list = new ArrayList<>();
        elements.forEach(list::add);
        return list;
    }
}