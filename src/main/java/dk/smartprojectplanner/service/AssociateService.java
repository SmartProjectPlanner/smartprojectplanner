package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.repository.AssociateRepository;
import dk.smartprojectplanner.utility.AssociateValidator;
import org.springframework.stereotype.Service;

@Service
public class AssociateService {

    private final AssociateRepository associateRepository;

    ///NOTE TO SELF: Overvej constructor injection i stedet for (Tror det er lavere kobling??) Undersøg nærmere tirsdag d. 1 december.
    private final AssociateValidator associateValidator = new AssociateValidator();

    public AssociateService(AssociateRepository associateRepository){
        this.associateRepository = associateRepository;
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
                    "Email already exists. PLease user a different email."
            );
        }

        //Kalder på create metoden i AssociateRepository.
        associateRepository.create(associate);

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