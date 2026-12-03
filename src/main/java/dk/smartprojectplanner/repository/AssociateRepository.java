package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Handles databaseoperations for Associates
 */
@Repository
public class AssociateRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the repository with access to the database through JdbcTemplate
     *
     * @param jdbcTemplate handles SQL-queries
     */
    public AssociateRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    /**
     * Creates an associate in the associate table in the smartprojectplanner database.
     * @param associate from user input
     * Uses SQL INSERT INTO associate(the table), with placeholder values ?, for name, email and workingHoursPerDay, replaced by user-input
     */
    public void create(Associate associate){

        String sql = "INSERT INTO associate (name, email, workingHoursPerDay) VALUES (?, ?, ?)";

        jdbcTemplate.update(sql, associate.getName(), associate.getEmail(), associate.getWorkingHoursPerDay());
    }


    /**
     * Finds an associate via email
     * @param email user input
     * creates a list of associates
     * @return turns list of associates in to a stream and finds the first, which is then returned.
     */
    public Optional<Associate> findByEmail(String email) {

        String sql = "SELECT * FROM associate WHERE email = ?";

        List<Associate> associates = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Associate.class),
                email
        );

        return associates.stream().findFirst();
    }


    /**
     * Finds all assoicates
     * @return a list of all associates
     */
    public List<Associate> findAll(){

        String sql = "SELECT * FROM associate";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Associate.class));
    }


    /**
     * Finds a specific associate
     * @param id the id of an associate
     * @return turns list of associates in to a stream and finds the first, which is then returned.
     */
    public Optional<Associate> findById(int id) {

        String sql = "SELECT * FROM associate WHERE id = ?";

        List<Associate> associates = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Associate.class),id);

        return associates.stream().findFirst();
    }


    //Note to self, overvej om denne metode skal være en boolean der returnere rowsAffected > 0 så vi kan tjekke om den opdaterer
    //Tilføj kun hvis det skal bruges.

    /**
     * Update method for an associate
     * @param associate object
     * Uses jdbcTemplate.update(...) with getters from model class Associate
     */
    public void update(Associate associate) {

        String sql = "UPDATE associate  SET name = ?, email = ?, working_hours_per_day = ? WHERE id =?";

        jdbcTemplate.update(sql,
                associate.getName(),
                associate.getEmail(),
                associate.getWorkingHoursPerDay(),
                associate.getId());
    }


    /**
     * Deletes a specific associate from the table
     * @param id unique identifier for an associate (Primary Key)
     * @return true if rowsAffected is greater than 0 if not returns false
     */
    public boolean delete(int id){
        String sql = "DELETE FROM associate WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, id);

        return rowsAffected > 0;
    }
}
