package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.repository.AssociateRepository;
import dk.smartprojectplanner.utility.AssociateValidator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service handling the business logi for associates.
 * Validates associates using AssociateValidator and uses
 * AssociateRepository to access the database.
 */
@Service
public class AssociateService {

    private final AssociateRepository associateRepository;

    private final AssociateValidator associateValidator;

    /**
     * Creates the service.
     *
     * @param associateRepository   the repository used to access associate data
     * @param associateValidator    the validator used to validate associate data
     */
    public AssociateService(AssociateRepository associateRepository, AssociateValidator associateValidator){
        this.associateRepository = associateRepository;
        this.associateValidator = associateValidator;
    }

    /**
     * Receives the object from controller class, uses helping method validate from AssociateValidator class.
     * Calls the create() method in repository, unless validation returns true then an exception is thrown.
     * uses the AssociateValidator method validate().
     *
     * @param associate object variable from controller
     */
    public void createAssociate(Associate associate){

        //Kalder på valideringsmetoden i AssociateValidator klassen i Utility-pakken.
        associateValidator.validate(associate);

        //Hvis hjælpemetoden emailExists er true, kaster vi en exception og en fejlbesked der skal fanges i controlleren.
        if (emailExists(associate.getEmail())){
            throw new IllegalArgumentException(
                    "Email already exists. Please use a different email."
            );
        }
        //Kalder på create metoden i AssociateRepository.
        associateRepository.save(associate);
    }

    /**
     * Finds all associates that uses AssociateRepository's method findAll().
     *
     * @return a list of associates, if it is not empty - otherwise throw exception.
     */
    public List<Associate> getAllAssociates(){

        List<Associate> associates = associateRepository.findAll();
        if (associates.isEmpty()){

            //Indsæt her en custom exception: NoAssociateFoundException
            throw new IllegalArgumentException("The list is empty.");
        }
        return associates;
    }

    /**
     * Finds a specific associate that uses AssociateRepository's method findById().
     *
     * @param id unique identifier for an associate
     * @return an associate with the id from input, else throws new exception with errormessage.
     */
    public Associate getAssociateById(int id) {
        return associateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Associate with id: " + id + " does not exist."));
    }

    /**
     * Update a specific associate.
     *
     * @param associate associate object to update
     */
    public void updateAssociate(Associate associate) {

        //Checks if the associate exists, if it doesn't then we throw an exception.
        associateRepository.findById(associate.getId())
                .orElseThrow(() -> new IllegalArgumentException("Associate does not exist."));

        //Checks if the email that is updated already exists using the findByEmail method from AssociateRepository
        //The result is an Optional with either an associate (meaning it already exists) or empty (meaning it does not).
        Optional<Associate> emailOwner = associateRepository.findByEmail(associate.getEmail());

        //If the email exists, and it belongs to another associate (another id) then we throw an exception.
        if (emailOwner.isPresent() && emailOwner.get().getId() != associate.getId()) {
            throw new IllegalArgumentException("Email already exists. Please use a different email.");
        }

        //Uses the helping method from AssociateValidator class to validate the associate before it updates
        associateValidator.validate(associate);

        //If the previous checks "pass" then we save the updates in the database.
        associateRepository.update(associate);
    }

    /**
     * Deletes a specific associate.
     *
     * @param id unique identifier for an associate
     * throws exception if deleted is false - uses boolean from delete() method in AssociateRepository
     */
    public void deleteAssociate(int id) {
        boolean deleted = associateRepository.delete(id);

        if (!deleted) {
            throw new IllegalArgumentException("Associate with id: " + id + " does not exist.");
        }
    }

    /**
     * Private helping method to check if email exists.
     *
     * @param email input from user
     * @return true or false, based on the check in the database: true if email already exists in the database, false if it doesn't
     */
    private boolean emailExists(String email){
        return associateRepository.findByEmail(email).isPresent();
    }
}