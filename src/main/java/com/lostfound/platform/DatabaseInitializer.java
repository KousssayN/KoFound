package com.lostfound.platform;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // Create the function and trigger for search_vector
        String createFunction = """
            CREATE OR REPLACE FUNCTION reports_search_vector_update() RETURNS trigger AS $$
            BEGIN
                NEW.search_vector := 
                    setweight(to_tsvector('english', coalesce(NEW.title, '')), 'A') ||
                    setweight(to_tsvector('english', coalesce(NEW.description, '')), 'B');
                RETURN NEW;
            END;
            $$ LANGUAGE plpgsql;
            """;
        
        String createTrigger = """
            DROP TRIGGER IF EXISTS reports_search_vector_trigger ON reports;
            CREATE TRIGGER reports_search_vector_trigger
                BEFORE INSERT OR UPDATE ON reports
                FOR EACH ROW EXECUTE FUNCTION reports_search_vector_update();
            """;
        
        String updateExisting = """
            UPDATE reports SET title = title WHERE search_vector IS NULL;
            """;
        
        try {
            jdbcTemplate.execute(createFunction);
            jdbcTemplate.execute(createTrigger);
            jdbcTemplate.execute(updateExisting);
            System.out.println("Full-text search trigger initialized.");
        } catch (Exception e) {
            System.out.println("Error initializing trigger (table might not exist yet): " + e.getMessage());
        }
        try {
    jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS pg_trgm");
    System.out.println("pg_trgm extension enabled.");
} catch (Exception e) {
    System.out.println("Could not enable pg_trgm: " + e.getMessage());
}
    }
}