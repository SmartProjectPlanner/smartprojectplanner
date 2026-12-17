package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.ProjectManager;
import dk.smartprojectplanner.repository.ProjectManagerRepository;
import dk.smartprojectplanner.utility.ProjectManagerValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ProjectManagerService.
 * The repository is mocked, while the validator and the password encoder are real objects
 * wrapped in spies, so the real validation and BCrypt hashing run in the tests.
 */
@ExtendWith(MockitoExtension.class)
class ProjectManagerServiceTest{


    @Spy
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Mock
    private ProjectManagerRepository projectManagerRepository;

    @Spy
    private ProjectManagerValidator projectManagerValidator;

    @InjectMocks
    private ProjectManagerService projectManagerService;

    /**
     * Creates the service with the mocked repository and the spies before each test.
     */
    @BeforeEach
    void setUp(){
        projectManagerService =
                new ProjectManagerService(projectManagerRepository, passwordEncoder, projectManagerValidator);

        passwordEncoder = new BCryptPasswordEncoder();
    }

    //----loginReturns----

    /**
     * Verifies that login returns the project manager, when the email exists
     * and the password matches the stored hash.
     */
    @Test
    void loginReturnsProjectManagerWhenCredentialsAreCorrect() {
        String email = "villa@denseje.dk";
        String password = "Test1234";

        ProjectManager expectedProjectManager = new ProjectManager(
                1,
                "Villa",
                email,
                passwordEncoder.encode(password)
        );

        when(projectManagerRepository.findByEmail(email))
                .thenReturn(Optional.of(expectedProjectManager));

        ProjectManager actualProjectManager = projectManagerService.login(email, password);

        assertSame(expectedProjectManager, actualProjectManager);
    }

    //----loginThrows----

    /**
     * Verifies that login throws an exception with a generic error message
     * when the email exists but the password is incorrect.
     */
    @Test
    void loginThrowsExceptionsWhenPasswordIsIncorrect(){
        String email = "villa@denseje.dk";
        String correctPassword = "Test1234";
        String incorrectPassword = "WrongPasswordHoney";

        ProjectManager projectManager = new ProjectManager(
                1,
                "Villa",
                email,
                passwordEncoder.encode(correctPassword)
        );

        when(projectManagerRepository.findByEmail(email))
                .thenReturn(Optional.of(projectManager));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> projectManagerService.login(email, incorrectPassword)
        );

        assertEquals(
                "Invalid email or password", exception.getMessage()
        );
    }

    /**
     * Verifies that login throws an exception with the same generic error message
     * when no project manager exists with the given email.
     */
    @Test
    void loginThrowsExceptionWhenEmailIsUnkown(){
        String email = "villa@denmindreseje.dk";
        String password ="Test1234";

        when(projectManagerRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> projectManagerService.login(email, password)
        );

        assertEquals(
                "Invalid email or password", exception.getMessage()
        );
    }

    //----savesRegisteredUser----

    /**
     * Verifies that registering saves the project manager together with a hashed password,
     * and that the hash matches the original password.
     */
    @Test
    void savesRegisteredUserAndHashedPassword() {

        ProjectManager newProjectManager = new ProjectManager(1, "Carl", "carl@gmail.com", "321");

        projectManagerService.register(newProjectManager);

        ArgumentCaptor<ProjectManager> captor = forClass(ProjectManager.class);
        var hashCaptor = forClass(String.class);
        verify(projectManagerRepository).save(captor.capture(), hashCaptor.capture());

        ProjectManager saved = captor.getValue();
        assertEquals("Carl", saved.getName());
        assertEquals("carl@gmail.com", saved.getEmail());
        assertEquals(passwordEncoder.matches("321", hashCaptor.getValue()), true);

    }

    //----register----

    /**
     * Verifies that registering a project manager with a blank name throws an exception.
     */
    @Test
    void registerNameIsBlank() {

        ProjectManager newProjectManager = new ProjectManager(1, "", "samuel@gmail.com", "code");

        assertThatThrownBy(() -> projectManagerService.register(newProjectManager))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Name can not be blank");
    }

    /**
     * Verifies that registering a project manager with an email without "@" throws an exception.
     */
    @Test
    void registerEmailWrongFormat() {

        ProjectManager newProjectManager = new ProjectManager(1, "simon", "simongmail.com", "denBedsteIverden");

        assertThatThrownBy(() -> projectManagerService.register(newProjectManager))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email is invalid");
    }

    /**
     * Verifies that registering a project manager with a blank email throws exception.
     */
    @Test
    void registerEmailIsBlack() {

        ProjectManager newProjectManager = new ProjectManager(1, "lauge", "", "kode");

        assertThatThrownBy(() -> projectManagerService.register(newProjectManager))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email is invalid");
    }
}