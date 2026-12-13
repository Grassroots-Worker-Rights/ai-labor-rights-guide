package com.angeasla.ai_labor_rights_guide.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies JSON deserialization (Jackson 3 / Spring Boot 4) and routing across /api/calc/* endpoints,
 * especially omitted optional fields (e.g. year on /xmas-bonus, weeklyHours on /overtime-rates).
 */
class CalculatorControllerTest {

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new CalculatorController()).build();
    }

    @Test
    void xmasBonus_acceptsOmittedYear() throws Exception {
        mvc.perform(post("/api/calc/xmas-bonus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"monthlySalary": 1200, "workedDays": 245}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value(1200.0))
                .andExpect(jsonPath("$.amount").value(1250.0))
                .andExpect(jsonPath("$.units").value(25.0));
    }

    @Test
    void xmasDaily_and_xmasPartTime_useDistinctFormulas() throws Exception {
        mvc.perform(post("/api/calc/xmas-daily")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dailyWage": 48, "workedDays": 95}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(500.0))
                .andExpect(jsonPath("$.units").value(10.0));

        mvc.perform(post("/api/calc/xmas-part-time")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dailyWage": 45, "workedDays": 80}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value(450.0))
                .andExpect(jsonPath("$.amount").value(468.75))
                .andExpect(jsonPath("$.units").value(10.0));
    }

    @Test
    void easterBonus_acceptsOmittedYear() throws Exception {
        mvc.perform(post("/api/calc/easter-bonus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"monthlySalary": 1000, "workedDays": 120}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value(500.0));
    }

    @Test
    void overtimeRates_acceptsOmittedAndExplicitWeeklyHours() throws Exception {
        mvc.perform(post("/api/calc/overtime-rates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"monthlySalary": 1000, "hourlyWage": 0, "legalMonthlySalary": 1000, "sixDay": false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hourlyRate").value(6.0));

        mvc.perform(post("/api/calc/overtime-rates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"monthlySalary": 500, "hourlyWage": 0, "legalMonthlySalary": 500, "sixDay": false, "weeklyHours": 20}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hourlyRate").value(6.0));
    }
}
