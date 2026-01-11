package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.UserAuthRepositoryInterface;
import org.example.exception.InvalidCredentialsException;
import org.example.exception.InvalidInputException;
import org.example.models.dto.request.LoginRequest;
import org.example.models.dto.request.RegistrationRequest;
import org.example.models.dto.response.LoginResponse;
import org.example.models.dto.response.RegistrationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserAuthRepositoryInterface userRepo;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserAuthRepositoryInterface.class);
        authService = new AuthService(userRepo);
    }

    /* ---------------- register ---------------- */

    @Test
    void register_success_with_names() throws SQLException {

        RegistrationRequest request = new RegistrationRequest();
        request.setUsername("validUser");
        request.setPassword("securePassword");
        request.setFirstName("Max");
        request.setLastName("Mustermann");

        UUID userId = UUID.randomUUID();

        when(userRepo.userExists("validUser")).thenReturn(false);

        when(userRepo.saveUser(
                eq("validUser"),
                anyString(),
                eq("Max"),
                eq("Mustermann")
        )).thenReturn(userId);

        RegistrationResponse response = authService.register(request);

        assertEquals(userId, response.getId());
        assertEquals("validUser", response.getUsername());
        assertEquals("Max", response.getFirstName());
        assertEquals("Mustermann", response.getLastName());
    }


    @Test
    void register_missingUsernameOrPassword_throwsException() {
        RegistrationRequest request = new RegistrationRequest();
        request.setUsername(null);
        request.setPassword("");

        assertThrows(
                InvalidInputException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(userRepo);
    }

    @Test
    void register_invalidLength_throwsException() {
        RegistrationRequest request = new RegistrationRequest();
        request.setUsername("usr");
        request.setPassword("123");

        assertThrows(
                InvalidInputException.class,
                () -> authService.register(request)
        );
    }

    @Test
    void register_userAlreadyExists_throwsException() throws SQLException {
        RegistrationRequest request = new RegistrationRequest();
        request.setUsername("existingUser");
        request.setPassword("password123");

        when(userRepo.userExists("existingUser")).thenReturn(true);

        assertThrows(
                InvalidInputException.class,
                () -> authService.register(request)
        );
    }

    /* ---------------- login ---------------- */

    @Test
    void login_success() throws SQLException {
        LoginRequest request =
                new LoginRequest("user", "password");

        UUID userId = UUID.randomUUID();
        String hashed = at.favre.lib.crypto.bcrypt.BCrypt
                .withDefaults()
                .hashToString(12, "password".toCharArray());

        ResultSet rs = mock(ResultSet.class);

        when(userRepo.findUserByUsername("user")).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("id")).thenReturn(userId.toString());
        when(rs.getString("password_hash")).thenReturn(hashed);

        LoginResponse response = authService.login(request);

        assertEquals(userId, response.getUserId());
        assertNotNull(response.getToken());
        verify(userRepo).saveAuthToken(any(UUID.class), eq(userId));
    }

    @Test
    void login_missingInput_throwsException() {
        LoginRequest request = new LoginRequest("", null);

        assertThrows(
                InvalidInputException.class,
                () -> authService.login(request)
        );
    }

    @Test
    void login_userDoesNotExist_throwsException() throws SQLException {
        LoginRequest request =
                new LoginRequest("ghost", "password");

        ResultSet rs = mock(ResultSet.class);
        when(userRepo.findUserByUsername("ghost")).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );
    }

    @Test
    void login_wrongPassword_throwsException() throws SQLException {
        LoginRequest request =
                new LoginRequest("user", "wrong");

        UUID userId = UUID.randomUUID();
        String hashed = at.favre.lib.crypto.bcrypt.BCrypt
                .withDefaults()
                .hashToString(12, "correct".toCharArray());

        ResultSet rs = mock(ResultSet.class);

        when(userRepo.findUserByUsername("user")).thenReturn(rs);
        when(rs.next()).thenReturn(true);
        when(rs.getString("id")).thenReturn(userId.toString());
        when(rs.getString("password_hash")).thenReturn(hashed);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );
    }

    /* ---------------- validateToken ---------------- */

    @Test
    void validateToken_nullHeader_returnsNull() throws SQLException {
        assertNull(authService.validateToken(null));
    }

    @Test
    void validateToken_success() throws SQLException {
        UUID token = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(userRepo.validateUser(token)).thenReturn(userId);

        UUID result =
                authService.validateToken("Bearer " + token);

        assertEquals(userId, result);
    }
}
