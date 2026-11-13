package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.User;

import tools.jackson.databind.ObjectMapper;

/**
 * Test the User File Repository class
 *
 * @author Team 1A
 */
@Tag("Persistence-tier")
public class UserFileRepositoryTest {

    @TempDir
    Path tempDir;

    private Path usersFile;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        usersFile = tempDir.resolve("users.json");
        objectMapper = new ObjectMapper();
    }

    /**
     * Creates a fresh repository that reads from the test file,
     * simulating restarting the application.
     */
    private UserFileRepository newRepository() {
        return new UserFileRepository(usersFile.toString(), objectMapper);
    }

    // By: Rumesh Gus
    @Test
    public void load_noFile_noUsers() {
        // Invoke
        UserFileRepository repo = newRepository();

        // Analyze
        assertTrue(repo.get("rumesh").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void load_existingFile_usersLoaded() throws Exception {
        // Setup
        Files.writeString(usersFile, """
                {
                  "rumesh": {"username": "rumesh", "passwordHash": "hash1", "salt": "salt1"}
                }
                """);

        // Invoke
        Optional<User> user = newRepository().get("rumesh");

        // Analyze
        assertEquals(Optional.of(new User("rumesh", "hash1", "salt1")), user);
    }

    // By: Rumesh Gus
    @Test
    public void create_newUser_savedToFile() {
        // Setup
        User user = new User("rumesh", "hash1", "salt1");

        // Invoke
        boolean created = newRepository().create(user);

        // Analyze
        assertTrue(created);
        assertTrue(Files.exists(usersFile));
        // A new repository is like restarting the server
        assertEquals(Optional.of(user), newRepository().get("rumesh"));
    }

    // By: Rumesh Gus
    @Test
    public void create_takenUsername_falseAndOriginalKept() {
        // Setup
        UserFileRepository repo = newRepository();
        repo.create(new User("rumesh", "hash1", "salt1"));

        // Invoke
        boolean created = repo.create(new User("rumesh", "hash2", "salt2"));

        // Analyze
        assertFalse(created);
        assertEquals("hash1", newRepository().get("rumesh").get().passwordHash());
    }

    // By: Rumesh Gus
    @Test
    public void update_existingUser_savedToFile() {
        // Setup
        UserFileRepository repo = newRepository();
        repo.create(new User("rumesh", "hash1", "salt1"));

        // Invoke
        boolean updated = repo.update(new User("rumesh", "hash2", "salt2"));

        // Analyze
        assertTrue(updated);
        assertEquals(Optional.of(new User("rumesh", "hash2", "salt2")), newRepository().get("rumesh"));
    }

    // By: Rumesh Gus
    @Test
    public void update_unknownUser_false() {
        // Setup
        UserFileRepository repo = newRepository();

        // Invoke
        boolean updated = repo.update(new User("nobody", "hash1", "salt1"));

        // Analyze
        assertFalse(updated);
        assertTrue(repo.get("nobody").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void create_manyUsers_allSaved() {
        // Setup
        UserFileRepository repo = newRepository();

        // Invoke
        repo.create(new User("admin", "hashA", "saltA"));
        repo.create(new User("rumesh", "hashR", "saltR"));

        // Analyze
        UserFileRepository reloaded = newRepository();
        assertTrue(reloaded.get("admin").isPresent());
        assertTrue(reloaded.get("rumesh").isPresent());
    }

    // By: Rumesh Gus
    @Test
    public void create_cannotWriteFile_throws() {
        // Setup: the folder for the file doesn't exist, so saving fails
        usersFile = tempDir.resolve("missing-folder").resolve("users.json");
        UserFileRepository repo = newRepository();

        // Invoke & Analyze
        assertThrows(RuntimeException.class,
                () -> repo.create(new User("rumesh", "hash1", "salt1")));
    }
}

