package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private final DataStore data = DataStore.getInstance();
    private final AuthService auth = new AuthService(data);

    @BeforeEach
    void reset() {
        data.reset();
    }

    @Test
    @DisplayName("TC_JU_01 - Active account and trimmed username")
    void loginActiveUser() {
        User user = auth.login(" admin ", "Admin123");
        assertNotNull(user);
        assertAll(() -> assertEquals("admin", user.getUsername()),
                () -> assertEquals("ADMIN", user.getRole()), () -> assertTrue(user.isActive()));
    }

    @Test
    @DisplayName("TC_JU_02 - Locked account raises an exception")
    void rejectsLockedUser() {
        var error = assertThrows(IllegalStateException.class,
                () -> auth.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", error.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_03 [{index}]")
    @CsvSource({
            "5,  A1a, false", "6, A1a, true", "7, A1a, true", "31, A1a, true",
            "32, A1a, true", "33, A1a, false",
            "6, 'A1 ', false", "6, aaa, false", "6, 111111, false"
    })
    void validatesPasswordBoundariesAndComposition(int length, String prefix, boolean expected) {
        String password = prefix + "a".repeat(length - prefix.length());
        assertEquals(expected, auth.isValidPassword(password));
    }

    @ParameterizedTest(name = "TC_JU_04 [{index}]")
    @CsvSource({"user_1, user_1", "' ab1 ', ab1", "qa123456789012345678, qa123456789012345678"})
    void registersActiveUserWithTrimmedUsername(String username, String normalized) {
        User user = auth.register(username, " qa@example.test ", "Pass1234", "Pass1234");
        assertAll(() -> assertEquals("USER", user.getRole()),
                () -> assertTrue(user.isActive()),
                () -> assertEquals("qa@example.test", user.getEmail()),
                () -> assertSame(user, data.findUserByUsername(normalized)));
    }

    @ParameterizedTest(name = "TC_JU_05 [{index}]")
    @CsvSource({
            "ab, qa@example.test, Pass1234, Tên đăng nhập phải",
            "qa1234567890123456789, qa@example.test, Pass1234, Tên đăng nhập phải",
            "admin, qa@example.test, Pass1234, Tên đăng nhập đã tồn tại",
            "fresh_user, admin@clinic.vn, Pass1234, Email đã được sử dụng",
            "fresh_user, invalid-email, Pass1234, Email không đúng định dạng",
            "fresh_user, qa@example.test, Wrong1234, Xác nhận mật khẩu không khớp"
    })
    void rejectsInvalidRegistration(String username, String email, String confirmation, String message) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> auth.register(username, email, "Pass1234", confirmation));
        assertTrue(error.getMessage().startsWith(message), error::getMessage);
        assertNull(data.findUserByUsername("fresh_user"));
    }
}
