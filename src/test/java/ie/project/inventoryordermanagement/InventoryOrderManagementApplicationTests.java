
package ie.project.inventoryordermanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "ADMIN_PASSWORD=test-admin-password",
        "STAFF_PASSWORD=test-staff-password"
})
class InventoryOrderManagementApplicationTests {

    @Test
    void contextLoads() {
    }
}
