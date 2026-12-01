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
     * calls the create method in repository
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
     * Method to find all associates that uses AssociateRepository's method findAll().
     * @return a list of associates, if it is not empty - otherwise throw exception.
     */
    public List<Associate> getAllAssociates(){

        List<Associate> associates = associateRepository.findAll();
        if (associates.isEmpty()){

            //Indsæt her en custom exception: NoAssociateFoundException
            throw new IllegalArgumentException("Listen er tom");
        }
        return associates;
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