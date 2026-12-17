package com.demo.selenium.tests;

import com.demo.selenium.pages.ServicesPage;
import com.demo.selenium.pages.ServicesPage.ServiceRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ServicesSeleniumTest extends SeleniumTestSupport {
    @Test
    @DisplayName("TC_SE_05 - Create and read a service with a fresh code")
    void createsNewService() throws IOException {
        ServicesPage services = loginAsAdmin();
        String code = createService(services);

        ServiceRow row = findRow(services, code);
        assertAll(() -> assertEquals("Khám QA", row.name()),
                () -> assertEquals(125_000, row.fee()),
                () -> assertEquals(10, row.quota()),
                () -> assertEquals("Nội khoa", row.department()));
        screenshot("TC_SE_05-create-success");
    }

    @Test
    @DisplayName("TC_SE_06 - Edit preserves the service ID and updates its name")
    void editsExistingService() {
        ServicesPage services = loginAsAdmin();
        String code = createService(services);
        ServiceRow original = findRow(services, code);
        services.openEdit(original);
        assertEquals(original.id(), services.selectedEditId());

        services.saveEditedName("Khám QA cập nhật");

        String feedback = services.feedback();
        List<ServiceRow> matching = services.rows().stream().filter(row -> row.code().equals(code)).toList();
        assertEquals(1, matching.size(), "Edit must leave exactly one row with the original code");
        ServiceRow updated = matching.get(0);
        assertAll("BUG-03: editing must update the existing service",
                () -> assertEquals("Cập nhật dịch vụ thành công", feedback),
                () -> assertEquals(original.id(), updated.id()),
                () -> assertEquals("Khám QA cập nhật", updated.name()));
    }

    @Test
    @DisplayName("TC_SE_07 - Delete removes the selected record")
    void deletesOwnService() {
        ServicesPage services = loginAsAdmin();
        String code = createService(services);
        services.delete(findRow(services, code));

        assertEquals("Đã xóa dịch vụ thành công", services.feedback());
        assertFalse(services.rows().stream().anyMatch(row -> row.code().equals(code)));
    }

    @Test
    @DisplayName("TC_SE_08 - Keyword search finds the intended service")
    void searchesCaseInsensitively() {
        ServicesPage services = loginAsAdmin();
        services.search("dv-005");

        assertEquals(List.of("DV-005"), services.rows().stream().map(ServiceRow::code).toList());
        assertEquals(0, findRow(services, "DV-005").quota());
    }

    private String createService(ServicesPage services) {
        String code = "DV-" + dataSuffix().toUpperCase(Locale.ROOT);
        services.create(code, "Khám QA", 125_000, 10, "Nội khoa");
        assertEquals("Thêm dịch vụ mới thành công", services.feedback());
        return code;
    }

    private ServiceRow findRow(ServicesPage services, String code) {
        return services.rows().stream().filter(row -> row.code().equals(code)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing service " + code));
    }
}
