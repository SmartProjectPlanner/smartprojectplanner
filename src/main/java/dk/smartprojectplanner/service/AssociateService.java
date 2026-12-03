package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.repository.AssociateRepository;
import dk.smartprojectplanner.utility.AssociateValidator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssociateService {

    private final AssociateRepository associateRepository;

    private final AssociateValidator associateValidator;

    public AssociateService(AssociateRepository associateRepository, AssociateValidator associateValidator){
        this.associateRepository = associateRepository;
        this.associateValidator = associateValidator;
    }

    /**
     * Receives the object from controller class, uses helping method validate from AssociateValidator class.
     * Calls the create() method in repository, unless validation returns true then an exception is thrown.
     * uses the AssociateValidator method validate()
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
        associateRepository.create(associate);

    }

    /**
     * Finds all associates that uses AssociateRepository's method findAll().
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
     * Update a specific associate
     * @param associate associate object to update
     * @param id id of the associate
     */
    public void updateTask(Associate associate, int id) {

        Associate existing = associateRepository.findById(associate.getId())
                .orElseThrow(() -> new IllegalArgumentException("Associate does not exist."));
        associate.setId(existing.getId());

        //Uses the helping method from AssociateValidator class to validate the associate before it updates
        associateValidator.validate(associate);
        associateRepository.update(associate);
    }

    /**
     * Deletes a specific associate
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
     * Private helping method to check if email exists
     * @param email input from user
     * @return true or false, based on the check in the database: true if email already exists in the database, false if it doesn't
     */
    private boolean emailExists(String email){
        return associateRepository.findByEmail(email).isPresent();
    }
}