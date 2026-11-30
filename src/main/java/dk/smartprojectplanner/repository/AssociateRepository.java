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
}
