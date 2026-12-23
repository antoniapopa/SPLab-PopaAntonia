package menu.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica faptul ca aplicatia lucreaza cu baza de date de pe cealalta masina.
 * Ruleaza doar daca variabila DB_URL este setata (altfel e sarit).
 * Nu modifica date, doar citeste.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RemoteDatabaseTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void connectsToRemotePostgreSql() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(5)).isTrue();
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            assertThat(connection.getMetaData().getURL()).doesNotContain("localhost").doesNotContain("h2");
        }
    }
}
