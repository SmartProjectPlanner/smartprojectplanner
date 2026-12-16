package dk.smartprojectplanner;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test for the application.
 * Verifies that the Spring application context loads with the "test" profile.
 */
@SpringBootTest
@ActiveProfiles("test")
class SmartprojectplannerApplicationTests {

	/**
	 * Fails if the application context cannot start, e.g. because of a missing bean
	 * or a configuration error.
	 */
	@Test
	void contextLoads() {
	}

}
