package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.ProjectManager;
import dk.smartprojectplanner.repository.ProjectManagerRepository;
import dk.smartprojectplanner.utility.ProjectManagerValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Handles business logic for registration and authentication project managers.
 */
@Service
public class ProjectManagerService {

    private final ProjectManagerRepository projectManagerRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProjectManagerValidator projectManagerValidator;

    /**
     * Creates the service.
     *
     * @param projectManagerRepository  the repository used to access project manager date
     * @param passwordEncoder           the encoder used to hash and verify passwords
     * @param projectManagerValidator   the validator used to validate project manager data
     */
    public ProjectManagerService(ProjectManagerRepository projectManagerRepository,
                                 PasswordEncoder passwordEncoder,
                                 ProjectManagerValidator projectManagerValidator) {
        this.projectManagerRepository = projectManagerRepository;
        this.passwordEncoder = passwordEncoder;
        this.projectManagerValidator = projectManagerValidator;
    }

    /**
     * Receives the object from controller class, uses validateUser method.
     * Uses passwordEncoder.encode to hash the password to the database.
     * Calls the save method in repository.
     *
     * @param projectManager object variable from controller
     */
    public void register(ProjectManager projectManager) {
        validateUser(projectManager);

        String HashedPassword = passwordEncoder.encode(projectManager.getPassword());

        projectManagerRepository.save(projectManager, HashedPassword);
    }

    /**
     * Checks if name is null/blank and checks if email is null or does not contain (@).
     *
     * @param projectManager object variable
     * @throws IllegalArgumentException name can not be blank
     * @throws IllegalArgumentException email is invalid
     * @throws IllegalArgumentException email already exists in database
     */
    private void validateUser(ProjectManager projectManager) {
       projectManagerValidator.validate(projectManager);

        List<String> existingEmails = projectManagerRepository.emailExists();

        for(String existingEmail : existingEmails) {
            if(projectManager.getEmail().equals(existingEmail)) {
                throw new IllegalArgumentException("E-mail already exists");
            }
        }
    }

    /**
     * Authenticates a project manager using an email and password.
     *
     * @param email email form user input
     * @param password plain-text password from user input
     * @return the authenticated project manager
     * @throws IllegalArgumentException if the login-information is incorrect
     */
    public ProjectManager login(String email, String password) {
        ProjectManager projectManager = projectManagerRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password")
                );
        if (!passwordEncoder.matches(
                password,
                projectManager.getPassword()
        )) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return projectManager;
    }
}