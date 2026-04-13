package in.gymflow;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(
		classes = {ApiApplication.class, TestcontainersConfiguration.class},
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {
				"gymflow.security.authentication-enabled=false",
				"gymflow.member.qr.signing-secret=test-member-qr-signing-secret-012345"
		})
class FlywayMigrationSmokeTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void appliesMemberSearchAndFilteringMigrationsAgainstFreshPostgres() {
		assertThat(count("""
				select count(*)
				from flyway_schema_history
				where success = true
				  and version in ('013', '014', '015', '016')
				""")).isEqualTo(4);
		assertThat(count("""
				select count(*)
				from information_schema.tables
				where table_schema = 'public'
				  and table_name in ('member_tags', 'member_tag_assignments', 'member_search_presets', 'member_bulk_actions')
				""")).isEqualTo(4);
		assertThat(count("""
				select count(*)
				from pg_constraint
				where conname = 'uk_members_org_id'
				""")).isEqualTo(1);
		assertThat(count("""
				select count(*)
				from pg_indexes
				where schemaname = 'public'
				  and indexname = 'idx_member_tag_assignments_org_tag_member'
				""")).isEqualTo(1);
		assertThat(count("""
				select count(*)
				from pg_constraint
				where conname = 'fk_member_bulk_actions_tag'
				""")).isEqualTo(1);
	}

	private long count(String sql) {
		return this.jdbcTemplate.queryForObject(sql, Long.class);
	}
}
