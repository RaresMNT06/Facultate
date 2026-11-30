==================================================================
LABORATORUL 5 - Persistenta in PostgreSQL (JDBC)
==================================================================

1. PORNIRE
------------------------------------------------------------------
- Proiectul este acum Gradle (build.gradle.kts); driverul JDBC
  org.postgresql:postgresql:42.7.7 este o dependenta Gradle.
- Gradle Wrapper 9.2.0 (prima versiune stabila care merge pe Java 25).
- Baza de date: in pgAdmin se creeaza baza "socialnetwork", apoi
  se ruleaza sql/socialnetwork.sql (Query Tool, F5). Scriptul poate
  fi rulat de mai multe ori (IF NOT EXISTS / ON CONFLICT DO NOTHING).
- Configurare: se copiaza src/main/resources/config.example.properties
  ca config.properties si se completeaza db.password.
  config.properties (cu parola reala) este in .gitignore.
- Tipul stocarii se schimba DOAR din config.properties:
  repository.type = MEMORY | FILE | DATABASE

2. BAZA DE DATE
------------------------------------------------------------------
users(id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
      first_name, last_name, email UNIQUE, password)  - toate NOT NULL
friendships(id1, id2 -> users(id) ON DELETE CASCADE,
            friends_from TIMESTAMP NOT NULL,
            PRIMARY KEY (id1, id2), CHECK (id1 < id2))

Decizii:
- Coloanele email si password sunt in plus fata de enunt, pentru ca
  User are email si parola inca din laboratorul 3.
- email este UNIQUE: doi utilizatori nu pot avea acelasi email.
- Stergerea prieteniilor unui utilizator sters: AMBELE variante.
  * ON DELETE CASCADE in baza de date: baza ramane consistenta si
    daca un utilizator e sters direct din pgAdmin.
  * Stergerea explicita in UserService.removeUser: este necesara
    pentru FILE si MEMORY, unde nu exista CASCADE. Ordinea este
    intai prieteniile, apoi utilizatorul, deci functioneaza si
    fara CASCADE (cheia straina nu este incalcata).

3. REPOSITORY-URILE JDBC
------------------------------------------------------------------
- UserDbRepository, FriendshipDbRepository implementeaza
  Repository<ID, E>; nu pastreaza nimic in memorie.
- Conexiunea: DriverManager.getConnection(url, user, password),
  cu parametrii primiti de la RepositoryFactory (din config).
- Connection, PreparedStatement, ResultSet: try-with-resources.
- Toate valorile se trimit prin PreparedStatement cu ? (setString,
  setLong, setTimestamp), niciodata prin concatenare -> fara SQL
  injection (testat cu numele  X'); DROP TABLE users; --).
- Contractul Repository: findOne -> null daca nu exista; save/update
  valideaza inainte; update pentru id inexistent intoarce entitatea
  (executeUpdate() == 0); delete intoarce entitatea stearsa;
  argument null -> IllegalArgumentException.

4. ID-UL GENERAT DE STOCARE
------------------------------------------------------------------
- UserService nu mai genereaza id-ul (generateId a fost scos).
- DATABASE: INSERT fara id + RETURN_GENERATED_KEYS ->
  getGeneratedKeys() -> entity.setId(...).
- FILE / MEMORY: InMemoryRepository.generateId() (Template Method,
  implicit null), suprascrisa in UserFileRepository si in
  UserInMemoryRepository (max + 1).
- UserValidator accepta id null (utilizator nou), dar respinge id <= 0.
- UI-ul afiseaza id-ul primit: "Added user with id N: ...".
- PostgreSQL nu refoloseste id-urile sterse (IDENTITY doar creste).

5. EXCEPTII
------------------------------------------------------------------
- SQLException se impacheteaza in RepositoryException (unchecked)
  prin DbErrors.wrap, care alege mesajul dupa SQLState:
    08xxx -> serverul nu raspunde (oprit)
    28xxx -> user / parola gresite
    3D000 -> baza de date nu exista
    23505 -> valoare duplicata (email)
    23503 -> cheie straina (utilizator inexistent)
    23514 -> CHECK incalcat
  Cauza originala se pastreaza (exception chaining).
- ConsoleUI afiseaza "Storage error: <mesaj>", fara stack trace,
  fara catch gol si fara catch (Exception e).

6. ALTE MODIFICARI
------------------------------------------------------------------
- Regula "fara ';'" s-a mutat din UserValidator in UserFileRepository:
  ';' este separatorul fisierului, deci este o regula a formatului
  de fisier, nu a domeniului. In baza de date ';' este text obisnuit.
- Lungimea maxima a numelui (regula lambda din Main) a crescut de la
  20 la 50, ca sa permita testul de SQL injection.
- Codul a fost mutat in src/main/java (structura Gradle);
  pachetele au ramas aceleasi.

7. DEMONSTRATIE
------------------------------------------------------------------
- CRUD verificat in pgAdmin (SELECT * FROM users / friendships).
- Id generat: Add user -> "Added user with id N".
- Datele raman dupa repornirea aplicatiei.
- repository.type schimbat intre DATABASE / FILE / MEMORY.
- Server oprit (services.msc -> Stop) -> mesaj "cannot connect...".
- Email duplicat -> mesaj "the value already exists...".
- Nume  X'); DROP TABLE users; --  salvat ca text obisnuit.

==================================================================
LABORATORUL 6 - Paginare (doar pentru repository.type=DATABASE)
==================================================================

1. CLASE NOI
------------------------------------------------------------------
- util.paging.Pageable(pageNumber, pageSize): pagina ceruta.
  pageNumber < 0 sau pageSize <= 0 -> IllegalArgumentException
  (verificat in constructor, deci un Pageable gresit nu poate exista).
  getOffset() = pageNumber * pageSize (OFFSET-ul din SQL).
- util.paging.Page<E>(elementsOnPage, totalNumberOfElements): pagina
  primita; getTotalPages(pageSize) = numarul de pagini (minim 1).
- repository.PagingRepository<ID, E> extends Repository<ID, E>:
  Page<E> findAllOnPage(Pageable). Interfata separata, pentru ca doar
  repository-ul DB pagineaza (Interface Segregation).
- repository.FriendshipPagingRepository: Page<User> findFriendsOnPage(
  Long userId, Pageable); service-ul depinde de interfata, nu de
  FriendshipDbRepository (DIP).

2. REPOSITORY-URILE DB
------------------------------------------------------------------
- UserDbRepository implements PagingRepository:
  pe ACEEASI conexiune: SELECT COUNT(*) FROM users, apoi
  SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?
- FriendshipDbRepository.findFriendsOnPage: un singur SELECT pentru
  prieteni, cu JOIN users:
    SELECT u.* FROM friendships f
    JOIN users u ON (u.id = f.id1 OR u.id = f.id2) AND u.id <> ?
    WHERE f.id1 = ? OR f.id2 = ?
    ORDER BY u.last_name, u.first_name, u.id LIMIT ? OFFSET ?
  Paginarea se face in SQL, nu in Java. Totalul de prieteni se citeste
  cu COUNT(*) pe aceeasi conexiune.
- UserDbRepository.extractUser a devenit static (package-private) ca sa
  fie folosit si pentru prieteni (DRY).

3. SERVICE SI UI
------------------------------------------------------------------
- page.size (config.properties) = numarul de elemente pe pagina,
  citit de RepositoryFactory.getPageSize().
- UserService.getUsersOnPage, FriendshipService.getFriendsOnPage:
  daca repository-ul stie sa pagineze (DATABASE) il folosesc; altfel
  (FILE / MEMORY) pagina se ia din lista in memorie (Page.fromList),
  ca aplicatia sa mearga pentru orice repository.type.
- O pagina dupa ultima intoarce o pagina goala (LIMIT/OFFSET fara randuri).
- ConsoleUI.browsePages: "Page x / y" si n / p / q; fiecare pagina se
  incarca din nou, deci numarul de pagini este mereu actualizat.
  UI-ul nu contine SQL.

4. DEMONSTRATIE
------------------------------------------------------------------
- Navigare: 5 (Show users) -> n / p / q.
- Numarul de pagini dupa adaugare / stergere: cand se umple o pagina
  noua apare o pagina in plus; dupa stergere dispare.
- Utilizator fara prieteni: 7 -> "This user has no friends.", Page 1 / 1.


==================================================================
LABORATORUL 7 - Interfata grafica JavaFX si cereri de prietenie
==================================================================

1. PORNIRE
------------------------------------------------------------------
- Se ruleaza sql/friend_requests.sql pe baza socialnetwork (pgAdmin, F5).
- Clasa de pornire: app.StartApplication (JavaFX). Meniul din consola
  (ConsoleUI si vechiul Main) a fost inlocuit de interfata grafica.
- build.gradle.kts: pluginul org.openjfx.javafxplugin cu javafx.controls
  si javafx.fxml; application cu mainModule = socialnetwork si
  mainClass = app.StartApplication.
- module-info.java (modulul socialnetwork), ca in exemplul JavaFXSimple:
    requires javafx.controls, javafx.fxml, java.sql, org.postgresql.jdbc;
    opens controller to javafx.fxml   (campurile @FXML si metodele onX);
    opens model, dto to javafx.base   (PropertyValueFactory citeste getter-ele);
    exports app                       (JavaFX porneste StartApplication).
  Cu module, nicio clasa nu mai poate sta in pachetul implicit, de aceea
  Main a fost scos si pornirea este in pachetul app.
- Ferestrele sunt in src/main/resources/views (main-view.fxml,
  edit-user-view.fxml) si se incarca cu getClassLoader().getResource(...):
  IntelliJ pune clasele pe module path si resursele separat, iar
  Class.getResource cauta doar in modul.

2. ARHITECTURA (MVC + Observer)
------------------------------------------------------------------
- View: main-view.fxml, edit-user-view.fxml.
- Controller: MainController (fereastra principala), EditUserController
  (formularul de adaugare / editare), MessageAlert (mesaje).
  Controllerele apeleaza doar service-urile, fara SQL.
- StartApplication creeaza repository-urile prin RepositoryFactory si
  service-urile, apoi le da controllerului prin setServices(...).
- Observer (pachetele util.observer si util.events, langa util.paging):
  Observer, Observable, AbstractObservable (lista de observatori scrisa o
  singura data), Event, ChangeEventType (ADD / UPDATE / DELETE),
  EntityChangeEvent.
  UserService, FriendshipService si FriendRequestService extind
  AbstractObservable<EntityChangeEvent> si trimit un eveniment dupa fiecare
  modificare. MainController este Observer: in update() reincarca
  ObservableList-urile (useri, prieteni, cereri) si numarul de pagini.

3. CERERI DE PRIETENIE
------------------------------------------------------------------
- FriendRequest(id, fromId, toId, status, date), status din enum
  FriendRequestStatus: PENDING / APPROVED / REJECTED.
- Tabela friend_requests(id generat, from_id si to_id chei straine catre
  users(id) ON DELETE CASCADE, status cu CHECK, date, CHECK from_id <> to_id).
- FriendRequestDbRepository implementeaza Repository<Long, FriendRequest>
  (JDBC). Pentru MEMORY si FILE cererile raman in memorie
  (FriendRequestInMemoryRepository), ca aplicatia sa porneasca oricum.
- FriendRequestValidator verifica datele cererii.
- Reguli (FriendRequestService):
  * nu se trimite cerere catre sine (IllegalArgumentException);
  * nu se trimite catre un prieten existent (DuplicateEntityException);
  * nu se trimite daca exista deja o cerere PENDING intre cei doi,
    in orice sens (DuplicateEntityException);
  * doar destinatarul raspunde, o singura data (IllegalArgumentException);
  * la APPROVED se salveaza prietenia.
- FriendRequestDTO: datele afisate in tabelul de cereri (numele
  expeditorului, data formatata, statusul).
- Userul selectat in tabel este userul curent (cerinta): pentru el se
  afiseaza prietenii (paginat) si cererile primite; Accept / Reject sunt
  active doar pe o cerere PENDING.

4. CRUD UTILIZATORI
------------------------------------------------------------------
- Add / Edit deschid acelasi formular intr-o fereastra separata:
  EditUserController.setService(service, stage, user), user = null la
  adaugare (ca EditMessageTaskController). Delete cere confirmare.
- UserService.updateUser este nou (modificarea unui utilizator).
- Tabelul si "Page x / y" se actualizeaza prin Observer.

5. EXCEPTII
------------------------------------------------------------------
- ValidationException, RepositoryException, IllegalArgumentException
  (si EntityNotFoundException, DuplicateEntityException) se afiseaza cu
  MessageAlert, cu mesaj specific; fara stack trace, fara catch gol si
  fara catch (Exception e) (MainController.runSafely, EditUserController.onSave).
- La pornire, ConfigurationException si RepositoryException se afiseaza
  intr-o fereastra de eroare, apoi aplicatia se inchide.

6. DEMONSTRATIE
------------------------------------------------------------------
- Cerere aprobata: Ion trimite cerere lui Dan; click pe Dan -> Accept ->
  apar prieteni la amandoi.
- Cerere respinsa: click pe destinatar -> Reject (status REJECTED).
- Cerere duplicata: din nou Ion -> Dan (sau Dan -> Ion) cat timp prima e
  PENDING -> mesaj de eroare.
- Statusurile in pgAdmin: SELECT * FROM friend_requests ORDER BY id;