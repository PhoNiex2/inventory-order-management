package ie.project.inventoryordermanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "ADMIN_PASSWORD=test-admin-password",
        "STAFF_PASSWORD=test-staff-password",

        "spring.datasource.url=jdbc:h2:mem:stockflowtest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",

        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=always",

        "logging.file.name=target/test-logs/inventory-management.log"
})
class InventoryOrderManagementApplicationTests {

    @Test
    void contextLoads() {
    }
}