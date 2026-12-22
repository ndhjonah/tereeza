package com.tereeza.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
@Order(1)
class ReferenceDataSeeder implements CommandLineRunner {

    private final JdbcClient jdbc;

    ReferenceDataSeeder(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        seedAgencies();
        seedDistricts();
        seedProblemTypes();
    }

    private void seedAgencies() {
        if (hasRows("select count(*) from agency")) {
            return;
        }
        agency("NWSC", "National Water and Sewerage Corporation");
        agency("UEDCL", "Uganda Electricity Distribution Company Limited");
        agency("UNRA", "Uganda National Roads Authority");
    }

    private void seedDistricts() {
        if (hasRows("select count(*) from district")) {
            return;
        }
        district("Kampala", 0.3476, 32.5825);
        district("Wakiso", 0.4044, 32.4594);
        district("Mukono", 0.3533, 32.7553);
        district("Jinja", 0.4244, 33.2042);
        district("Mbarara", -0.6072, 30.6545);
        district("Gulu", 2.7746, 32.2990);
        district("Mbale", 1.0821, 34.1750);
        district("Arua", 3.0200, 30.9110);
        district("Fort Portal", 0.6710, 30.2750);
        district("Lira", 2.2499, 32.8998);
    }

    private void seedProblemTypes() {
        if (hasRows("select count(*) from problem_type")) {
            return;
        }
        problemType("BROKEN_ROAD", "Broken road", false, "UNRA");
        problemType("WATER_PIPE_BURST", "Burst water pipe", true, "NWSC");
        problemType("WATER_LEAK", "Water leak", false, "NWSC");
        problemType("STREETLIGHT_OUT", "Streetlight not working", false, "UEDCL");
        problemType("FALLEN_POWER_LINE", "Fallen power line", true, "UEDCL");
    }

    private boolean hasRows(String countQuery) {
        Integer count = jdbc.sql(countQuery).query(Integer.class).single();
        return count > 0;
    }

    private void agency(String code, String name) {
        jdbc.sql("insert into agency (code, name, reward_amount_ugx, active) values (:code, :name, 1000, true)")
                .param("code", code)
                .param("name", name)
                .update();
    }

    private void district(String name, double latitude, double longitude) {
        jdbc.sql("insert into district (name, latitude, longitude) values (:name, :latitude, :longitude)")
                .param("name", name)
                .param("latitude", latitude)
                .param("longitude", longitude)
                .update();
    }

    private void problemType(String code, String label, boolean urgent, String agencyCode) {
        jdbc.sql("""
                        insert into problem_type (code, label, urgent, agency_id, active)
                        values (:code, :label, :urgent, (select id from agency where code = :agencyCode), true)
                        """)
                .param("code", code)
                .param("label", label)
                .param("urgent", urgent)
                .param("agencyCode", agencyCode)
                .update();
    }
}
