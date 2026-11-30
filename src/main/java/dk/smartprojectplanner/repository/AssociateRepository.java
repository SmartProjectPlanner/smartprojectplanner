package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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

    public void create(Associate associate){

        String sql = "INSERT INTO associate (name, email, workingHoursPerDay) VALUES (?, ?, ?)";

        jdbcTemplate.update(sql, associate.getName(), associate.getEmail(), associate.getWorkingHoursPerDay());
    }


    public Associate findByEmail(String email){

        String sql = "SELECT * FROM associate WHERE email = ?";

        return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Associate.class), email);
    }
}
