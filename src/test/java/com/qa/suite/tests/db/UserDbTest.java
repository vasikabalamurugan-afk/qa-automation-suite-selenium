package com.qa.suite.tests.db;

import com.qa.suite.db.DbUtil;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Database Tests")
@Feature("Data integrity")
public class UserDbTest {

    @Story("Seed data")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = "db", description = "Test data is seeded in test_users")
    public void seedDataIsPresent() {
        Map<String, Object> row = DbUtil.queryOne("SELECT COUNT(*) AS cnt FROM test_users");
        assertThat(((Number) row.get("cnt")).intValue()).isGreaterThan(0);
    }

    @Story("Data quality")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "db", description = "No duplicate usernames in expected_users")
    public void noDuplicateUsernamesInExpectedUsers() {
        List<Map<String, Object>> dupes = DbUtil.query(
                "SELECT username, COUNT(*) AS c FROM expected_users GROUP BY username HAVING COUNT(*) > 1");
        assertThat(dupes).isEmpty();
    }

    @Story("Data quality")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "db", description = "No empty emails in expected_users")
    public void noNullEmailsInExpectedUsers() {
        Map<String, Object> row = DbUtil.queryOne("SELECT COUNT(*) AS cnt FROM expected_users WHERE email IS NULL OR email = ''");
        assertThat(((Number) row.get("cnt")).intValue()).isZero();
    }

    @Story("Data quality")
    @Severity(SeverityLevel.MINOR)
    @Test(groups = "db", description = "All emails in expected_users have a valid format")
    public void emailsHaveValidFormat() {
        List<Map<String, Object>> rows = DbUtil.query("SELECT email FROM expected_users");
        assertThat(rows).extracting(r -> (String) r.get("email"))
                .allMatch(e -> e.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$"));
    }

    @Story("Constraints")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "db", description = "UNIQUE constraint rejects a duplicate username")
    public void uniqueConstraintRejectsDuplicateUsername() {
        // expected_users.username is UNIQUE and 'Bret' is already seeded (id 1)
        org.testng.Assert.assertThrows(RuntimeException.class, () ->
                DbUtil.update("INSERT INTO expected_users (id, username, email) VALUES (?, ?, ?)",
                        98, "Bret", "dup@qa.io"));
    }

    /** CRUD inside a transaction that is rolled back, so the shared data stays clean. */
    @Story("Transactions")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "db", description = "Insert, update and delete work inside a rolled-back transaction")
    public void insertUpdateDelete_thenRollback() throws Exception {
        try (Connection c = DbUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int inserted = DbUtil.update(c,
                        "INSERT INTO expected_users (id, username, email) VALUES (?, ?, ?)", 99, "tmp_user", "tmp@qa.io");
                assertThat(inserted).isEqualTo(1);

                DbUtil.update(c, "UPDATE expected_users SET email = ? WHERE id = ?", "new@qa.io", 99);
                List<Map<String, Object>> rows = DbUtil.query(c, "SELECT email FROM expected_users WHERE id = ?", 99);
                assertThat(rows.get(0).get("email")).isEqualTo("new@qa.io");

                DbUtil.update(c, "DELETE FROM expected_users WHERE id = ?", 99);
                assertThat(DbUtil.query(c, "SELECT id FROM expected_users WHERE id = ?", 99)).isEmpty();
            } finally {
                c.rollback();
            }
        }
        // Nothing leaked outside the transaction
        assertThat(DbUtil.query("SELECT id FROM expected_users WHERE id = ?", 99)).isEmpty();
    }
}