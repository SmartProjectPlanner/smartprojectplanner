package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.Associate;
import org.springframework.stereotype.Component;

/**
 * Validates associate data before it is used or saved.
 * Uses EmailValidator to validate the email address.
 */
@Component
public class AssociateValidator {

    private final EmailValidator emailValidator = new EmailValidator();

    /**
     * Helping method to validate an associate.
     *
     * @param associate from user-input.
     * @throws IllegalArgumentException if: associate is null, associate name is null or is blank,
     * email is null, blank or doesn't follow regex rules, if workingHoursPerDay is not greater than or exceeds 8
     */
    public void validate(Associate associate) {

        if(associate==null){
            throw new IllegalArgumentException(
                    "Associate cannot be null."
            );
        }

        if (associate.getName() == null || associate.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Associates name cannot be empty."
            );
        }
        //Her bruger vi emailValidatoreren metode validate() til at sende fejlbeskeder hvis email er null, blank & ikke følger vores regex.
        emailValidator.validate(associate.getEmail());

        Double workingHoursPerDay = associate.getWorkingHoursPerDay();

        //Tjekker om workingHoursPerDay er større end 0 og ikke er over 8.
        if (workingHoursPerDay == null || workingHoursPerDay <= 0 || workingHoursPerDay > 8) {
            throw new IllegalArgumentException(
                    "Associates working hours per day must be greater than 0 and cannot exceed 8 hours per day."
            );
        }
    }
}