package repository.factory;

import exceptions.ConfigurationException;
import model.Friendship;
import model.User;
import model.Tuple;
import repository.InMemoryRepository;
import repository.Repository;
import repository.db.FriendshipDbRepository;
import repository.db.UserDbRepository;
import repository.file.FriendshipFileRepository;
import repository.file.UserFileRepository;
import validators.Validator;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import repository.UserInMemoryRepository;

import repository.Repository;
import repository.FriendshipPagingRepository;
import model.FriendRequest;
import repository.FriendRequestInMemoryRepository;
import repository.db.FriendRequestDbRepository;

/**
 * Simple Factory pentru repository-uri.
 * Este singurul loc din aplicatie care cunoaste clasele concrete de repository;
 * tipul de persistenta si parametrii lui sunt cititi din config.properties.
 * Ambele repository-uri sunt create pentru acelasi tip de persistenta.
 */

public class RepositoryFactory {

    private static final String DEFAULT_CONFIG_FILE = "src/main/resources/config.properties";

    private final Properties properties;
    private final RepositoryType type;

    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userCreators;
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Tuple<Long, Long>, Friendship>>> friendshipCreators;
    private final Map<RepositoryType, Function<Validator<FriendRequest>, Repository<Long, FriendRequest>>> friendRequestCreators;

    /**
     * creeaza factory-ul folosind fisierul de configurare implicit
     *
     * @throws ConfigurationException daca fisierul lipseste sau repository.type este lipsa ori necunoscut
     */
    public RepositoryFactory() {
        this(DEFAULT_CONFIG_FILE);
    }

    /**
     * creeaza factory-ul folosind fisierul de configurare dat
     *
     * @param configFile - calea catre fisierul de configurare
     * @throws ConfigurationException daca fisierul lipseste sau repository.type este lipsa ori necunoscut
     */
    public RepositoryFactory(String configFile) {
        this.properties = loadProperties(configFile);
        this.type = readType();

        this.userCreators = Map.of(
                RepositoryType.MEMORY, UserInMemoryRepository::new,
                RepositoryType.FILE, validator -> new UserFileRepository(validator, getRequired("file.users")),
                RepositoryType.DATABASE, validator -> new UserDbRepository(validator,
                        getRequired("db.url"), getRequired("db.user"), getRequired("db.password")));
        this.friendshipCreators = Map.of(
                RepositoryType.MEMORY, InMemoryRepository::new,
                RepositoryType.FILE, validator -> new FriendshipFileRepository(validator, getRequired("file.friendships")),
                RepositoryType.DATABASE, validator -> new FriendshipDbRepository(validator,
                        getRequired("db.url"), getRequired("db.user"), getRequired("db.password")));

        this.friendRequestCreators = Map.of(
                RepositoryType.MEMORY, FriendRequestInMemoryRepository::new,
                RepositoryType.FILE, FriendRequestInMemoryRepository::new,
                RepositoryType.DATABASE, validator -> new FriendRequestDbRepository(validator,
                        getRequired("db.url"), getRequired("db.user"), getRequired("db.password")));
    }


    /**
     * @return tipul de persistenta citit din configurare
     */
    public RepositoryType getType() {
        return type;
    }

    /**
     * creeaza repository-ul de utilizatori pentru tipul de persistenta din configurare
     *
     * @param validator - strategia de validare pentru utilizatori
     * @return repository-ul de utilizatori (tipul abstract Repository)
     * @throws ConfigurationException daca tipul nu are creator sau lipseste un parametru necesar
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator) {
        return Optional.ofNullable(userCreators.get(type))
                .orElseThrow(() -> new ConfigurationException("No user repository for type: " + type))
                .apply(validator);
    }

    /**
     * creeaza repository-ul de prietenii pentru tipul de persistenta din configurare
     *
     * @param validator - strategia de validare pentru prietenii
     * @return repository-ul de prietenii (tipul abstract Repository)
     * @throws ConfigurationException daca tipul nu are creator sau lipseste un parametru necesar
     */
    public Repository<Tuple<Long, Long>, Friendship> createFriendshipRepository(Validator<Friendship> validator) {
        return Optional.ofNullable(friendshipCreators.get(type))
                .orElseThrow(() -> new ConfigurationException("No friendship repository for type: " + type))
                .apply(validator);
    }

    /**
     * creates the friend request repository for the storage type from the configuration
     *
     * @param validator - the validation strategy for friend requests
     * @return the friend request repository (the abstract type Repository)
     * @throws ConfigurationException if the type has no creator or a required key is missing
     */
    public Repository<Long, FriendRequest> createFriendRequestRepository(Validator<FriendRequest> validator) {
        return Optional.ofNullable(friendRequestCreators.get(type))
                .orElseThrow(() -> new ConfigurationException("No friend request repository for type: " + type))
                .apply(validator);
    }

    /**
     * incarca fisierul de configurare intr-un obiect Properties
     *
     * @param configFile - calea catre fisierul de configurare
     * @return proprietatile citite
     * @throws ConfigurationException daca fisierul nu poate fi citit
     */
    private static Properties loadProperties(String configFile) {
        Properties properties = new Properties();
        try (Reader reader = new FileReader(configFile, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException("Cannot load properties file: " + configFile, e);
        }
        return properties;
    }

    /**
     * @param key - cheia cautata in configurare
     * @return valoarea cheii, fara spatii la capete
     * @throws ConfigurationException daca cheia lipseste sau are valoare goala
     */
    private String getRequired(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Missing configuration key: " + key);
        }
        return value.trim();
    }

    /**
     * @return tipul de persistenta din cheia repository.type
     * @throws ConfigurationException daca valoarea lipseste sau nu este MEMORY, FILE ori DATABASE
     */
    private RepositoryType readType() {
        String value = getRequired("repository.type");
        try{
            return RepositoryType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e){
            throw new ConfigurationException("Unknown repository type: " + value+" (expected MEMORY, FILE or DATABASE)", e);
        }
    }

    /**
     * @return the number of elements on a page, from the key page.size
     * @throws ConfigurationException if the key is missing or is not a positive number
     */
    public int getPageSize() {
        String value = getRequired("page.size");
        try {
            int pageSize = Integer.parseInt(value);
            if (pageSize <= 0) {
                throw new ConfigurationException("page.size must be positive: " + value);
            }
            return pageSize;
        } catch (NumberFormatException e) {
            throw new ConfigurationException("page.size must be a number: " + value, e);
        }
    }

}
