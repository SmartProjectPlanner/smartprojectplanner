package dk.smartprojectplanner.utility;

/**
 * Validates email addresses entered by the user.
 */
public class EmailValidator {

    /**
     * Validates an email address.
     *
     * @param email string from user-input
     * @throws IllegalArgumentException with errormessage to the user if email is null, blank or if it doesn't match our regex.
     */
    public void validate(String email){
        if (email == null) {
            throw new IllegalArgumentException(
                    "Email cannot be null.");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty. Please enter an email.");
        }

        //Det er her vi validerer emailens format
        // ^ betyder at regex'en starter (I vores tilfælde i starten af teksten)
        // [] alt der er inde i disse firkantede parateser er hvilke tegn vi tillader i første del af emailen
        // [A-Za-z0-9+_.-] - i vores tilfælde a-z med både store og små bogstaver, tal fra 0-9 samt + _ . og -
        // + betyder at de forgående skal optræde mindst en gang, altså vi kan godt have blot et af tegnene, men også gerne flere.
        // @ betyder at der så efter "første del af emailen skal komme et @
        // [A-Za-z0-9+_.-] - det samme som før, hvilke tegn vi tillader, efterfulgt af + som siger det skal optræde mindst en gang
        // i regex strengen er dette \. et punktum. Da vi skriver i java kan vi ikke bare skrive \ alene pga syntax. Derfor skriver vi \\. regex modtager \.
        // Derefter er det blot hvilke tegn vi tillader efter punktummet altså kun bogstaver
        // Og til sidst inde i curly bracketsne har vi {2,} dette betyder mindst 2 gentagelser, så man f.eks godt kan skrive .dk til sidst.
        // $ er afslutning af regex

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")){
            throw new IllegalArgumentException(
                    "Invalid email format. Please enter a valid email address.(Cannot contain æ ø å) \n Example: villa@giganoob.com");
        }
    }
}