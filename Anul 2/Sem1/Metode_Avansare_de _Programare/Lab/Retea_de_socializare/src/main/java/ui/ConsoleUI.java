package ui;

import exceptions.DuplicateEntityException;
import exceptions.EntityNotFoundException;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import model.User;
import model.UserCriteria;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;

import java.util.List;
import java.util.Scanner;
import java.util.function.Predicate;

import util.paging.Page;

import java.util.ArrayList;
import java.util.function.IntFunction;

/**
 * Interfata cu utilizatorul in consola.
 */
public class ConsoleUI {

    private final UserService userService;
    private final CommunityService communityService;
    private final FriendshipService friendshipService;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * @param userService       service-ul de utilizatori
     * @param friendshipService service-ul de prietenii
     * @param communityService  service-ul de comunitati
     * @param pageSize          the number of elements on a page (page.size from config.properties)
     */
    public ConsoleUI(UserService userService, FriendshipService friendshipService,
                     CommunityService communityService, int pageSize) {
        this.userService = userService;
        this.communityService = communityService;
        this.friendshipService = friendshipService;
        this.scanner = new Scanner(System.in);
        this.pageSize = pageSize;
    }

    /**
     * Porneste bucla principala a aplicatiei.
     */
    public void run() {
        while (true) {
            printMenu();
            String option = scanner.nextLine().trim();
            try {
                switch (option) {
                    case "1": addUser(); break;
                    case "2": removeUser(); break;
                    case "3": addFriendship(); break;
                    case "4": removeFriendship(); break;
                    case "5": showUsers(); break;
                    case "6": showFriendships(); break;
                    case "7": showFriends(); break;
                    case "8": showCommunityCount(); break;
                    case "9": showMostSociableCommunity(); break;
                    case "10": searchUsers(); break;
                    case "0":
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (ValidationException | EntityNotFoundException | DuplicateEntityException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error: id must be a number.");
            } catch (RepositoryException e) {
                System.out.println("Storage error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== SOCIAL NETWORK =====");
        System.out.println("1. Add user");
        System.out.println("2. Remove user");
        System.out.println("3. Add friendship");
        System.out.println("4. Remove friendship");
        System.out.println("5. Show users");
        System.out.println("6. Show friendships");
        System.out.println("7. Show friends of a user");
        System.out.println("8. Number of communities");
        System.out.println("9. Most sociable community");
        System.out.println("10. Search users");
        System.out.println("0. Exit");
        System.out.print("Option: ");
    }

    /**
     * afiseaza elementele unei liste, cate unul pe linie, sau un mesaj daca lista e goala
     *
     * @param items        - elementele de afisat
     * @param emptyMessage - mesajul afisat cand lista e goala
     */
    private void printAll(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
        } else {
            items.forEach(System.out::println);
        }
    }

    private void addUser() {
        System.out.print("First name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        User user = userService.addUser(firstName, lastName, email, password);
        System.out.println("Added user with id " + user.getId() + ": " + user);
    }

    private void removeUser() {
        Long id = readId("User id: ");
        User user = userService.removeUser(id);
        System.out.println("Removed: " + user);
    }

    private void addFriendship() {
        Long id1 = readId("First user id: ");
        Long id2 = readId("Second user id: ");
        friendshipService.addFriendship(id1, id2);
        System.out.println("Friendship added.");
    }

    private void removeFriendship() {
        Long id1 = readId("First user id: ");
        Long id2 = readId("Second user id: ");
        friendshipService.removeFriendship(id1, id2);
        System.out.println("Friendship removed.");
    }

    private void showUsers() {
        browsePages(pageNumber -> userService.getUsersOnPage(pageNumber, pageSize), "No users.");
    }

    private void showFriends() {
        Long id = readId("User id: ");
        browsePages(pageNumber -> friendshipService.getFriendsOnPage(id, pageNumber, pageSize),
                "This user has no friends.");
    }

    /**
     * shows a list one page at a time, with "Page x / y" and navigation (n / p / q);
     * every page is loaded again, so the number of pages is always up to date
     *
     * @param loadPage     - loads the page with the given number (starting from 0)
     * @param emptyMessage - the message shown when the list is empty
     * @param <E>          - the type of the elements
     */
    private <E> void browsePages(IntFunction<Page<E>> loadPage, String emptyMessage) {
        int pageNumber = 0;
        while (true) {
            Page<E> page = loadPage.apply(pageNumber);
            int totalPages = page.getTotalPages(pageSize);
            if (pageNumber >= totalPages) {                 // pagina a disparut (ex. useri stersi)
                pageNumber = totalPages - 1;
                continue;
            }
            List<E> elements = new ArrayList<>();
            page.getElementsOnPage().forEach(elements::add);
            printAll(elements, emptyMessage);
            System.out.println("Page " + (pageNumber + 1) + " / " + totalPages);

            System.out.print("n = next, p = previous, q = back: ");
            String command = scanner.nextLine().trim().toLowerCase();
            switch (command) {
                case "n":
                    if (pageNumber < totalPages - 1) pageNumber++;
                    else System.out.println("This is the last page.");
                    break;
                case "p":
                    if (pageNumber > 0) pageNumber--;
                    else System.out.println("This is the first page.");
                    break;
                case "q":
                    return;
                default:
                    System.out.println("Invalid command.");
            }
        }
    }

    private void showFriendships() {
        printAll(friendshipService.getFriendships(), "No friendships.");
    }


    private void showCommunityCount() {
        System.out.println("Number of communities: " + communityService.countCommunities());
    }

    private void showMostSociableCommunity() {
        System.out.println("Most sociable community:");
        printAll(communityService.getMostSociableCommunity(), "No users.");
    }

    private Long readId(String message) {
        System.out.print(message);
        return Long.parseLong(scanner.nextLine().trim());
    }

    /**
     * cauta utilizatori dupa criterii combinate (UserCriteria + and / Predicate.not);
     * un criteriu lasat gol nu se aplica
     */
    private void searchUsers() {
        System.out.print("Last name (Enter = any): ");
        String lastName = scanner.nextLine().trim();
        System.out.print("First name starts with (Enter = any): ");
        String prefix = scanner.nextLine().trim();
        System.out.print("Email: 1 = only Gmail, 2 = without Gmail, Enter = any: ");
        String gmail = scanner.nextLine().trim();

        Predicate<User> criteria = u -> true;
        if (!lastName.isEmpty()) {
            criteria = criteria.and(UserCriteria.hasLastName(lastName));
        }
        if (!prefix.isEmpty()) {
            criteria = criteria.and(UserCriteria.firstNameStartsWith(prefix));
        }
        switch (gmail) {
            case "1": criteria = criteria.and(UserCriteria::hasGmail); break;
            case "2": criteria = criteria.and(Predicate.not(UserCriteria::hasGmail)); break;
            default: break;
        }

        printAll(userService.searchUsers(criteria), "No users found.");
    }
}