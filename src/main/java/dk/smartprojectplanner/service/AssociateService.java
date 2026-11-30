package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.repository.AssociateRepository;
import org.springframework.stereotype.Service;

@Service
public class AssociateService {
    private final AssociateRepository associateRepository;

    public AssociateService(AssociateRepository associateRepository){
        this.associateRepository = associateRepository;
    }

    public void createAssociate(String name, String email, double workingHoursPerDay){

    }

    private void validateAssociate (Associate associate){

        if (associate.getName() == null || associate.getName().isBlank()) {
            throw new IllegalArgumentException("Associates name cannot be empty, please enter a name.");
        }

        if (associate.getEmail() == null || associate.getEmail().isBlank()) {
            throw new IllegalArgumentException("Associates email cannot be empty, please enter a valid email.");
        }

        if (!isValidEmail(associate.getEmail())){
            throw new IllegalArgumentException("Email is not valid, please enter a valid email.");
        }

        if (associate.getWorkingHoursPerDay() > 8.0 || associate.getWorkingHoursPerDay() <= 0.0){
            throw new IllegalArgumentException("Associates working hours per day has to be between 0 and 8 hours, and cannot be negative or zero.");
        }
    }


    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean emailExists(String email){
        return associateRepository.findByEmail(email) !=null;
    }
}