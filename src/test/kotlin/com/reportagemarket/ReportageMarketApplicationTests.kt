package com.reportagemarket

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("dev")
class ReportageMarketApplicationTests {

    @Test
    fun contextLoads() {
        // Verifies the Spring context wires up without errors.
    }
}
