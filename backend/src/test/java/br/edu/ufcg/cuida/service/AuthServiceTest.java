package br.edu.ufcg.cuida.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ufcg.cuida.dto.AuthResponse;
import br.edu.ufcg.cuida.dto.ForgotPasswordRequest;
import br.edu.ufcg.cuida.dto.ForgotPasswordResponse;
import br.edu.ufcg.cuida.dto.LoginRequest;
import br.edu.ufcg.cuida.dto.RegisterRequest;
import br.edu.ufcg.cuida.dto.ResetPasswordRequest;
import br.edu.ufcg.cuida.exception.BusinessException;
import br.edu.ufcg.cuida.exception.ResourceNotFoundException;
import br.edu.ufcg.cuida.model.PasswordResetToken;
import br.edu.ufcg.cuida.model.User;
import br.edu.ufcg.cuida.model.UserRole;
import br.edu.ufcg.cuida.repository.PasswordResetTokenRepository;
import br.edu.ufcg.cuida.repository.UserRepository;
import br.edu.ufcg.cuida.security.JwtService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService(
                "ufcg-cuida-unit-test-secret-key-with-more-than-256-bits-length",
                3_600_000L
        );
        authService = new AuthService(
                userRepository,
                tokenRepository,
                passwordEncoder,
                jwtService,
                null,
                true,
                "noreply@cuida.ufcg.edu.br",
                "http://localhost:5173"
        );
    }

    @Test
    void shouldRegisterInstitutionalUserSuccessfully() {
        when(userRepository.existsByEmailIgnoreCase("joao.silva@estudante.ufcg.edu.br"))
                .thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            final User saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        final AuthResponse response = authService.register(new RegisterRequest(
                "João Pedro Silva",
                "JOAO.SILVA@ESTUDANTE.UFCG.EDU.BR",
                "Senha@123",
                "123110099"
        ));

        assertNotNull(response.token());
        assertEquals("João", response.user().firstName());
        assertEquals("joao.silva@estudante.ufcg.edu.br", response.user().email());
        assertEquals(UserRole.USER, response.user().role());
    }

    @Test
    void shouldRejectNonInstitutionalEmailOnRegister() {
        final RegisterRequest request = new RegisterRequest(
                "Carlos Lima",
                "carlos@gmail.com",
                "Senha@123",
                null
        );

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void shouldRejectDuplicateEmailOnRegister() {
        when(userRepository.existsByEmailIgnoreCase("ana@ccc.ufcg.edu.br")).thenReturn(true);

        final RegisterRequest request = new RegisterRequest(
                "Ana Souza",
                "ana@ccc.ufcg.edu.br",
                "Senha@123",
                null
        );

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void shouldLoginWithValidCredentialsAndRejectInvalidPassword() {
        final User user = new User(
                "ana@ccc.ufcg.edu.br",
                passwordEncoder.encode("Segredo123"),
                "Ana",
                "Ana Souza",
                null,
                UserRole.USER
        );
        user.setId(3L);
        when(userRepository.findByEmailIgnoreCase("ana@ccc.ufcg.edu.br"))
                .thenReturn(Optional.of(user));

        final AuthResponse auth = authService.login(new LoginRequest("ana@ccc.ufcg.edu.br", "Segredo123"));
        assertNotNull(auth.token());
        assertEquals("Ana", auth.user().firstName());

        assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("ana@ccc.ufcg.edu.br", "Errada999")));
    }

    @Test
    void shouldGenerateResetTokenInDemoModeAndFailForUnknownEmail() {
        final User user = new User("ana@ccc.ufcg.edu.br", "h", "Ana", "Ana", null, UserRole.USER);
        user.setId(5L);
        when(userRepository.findByEmailIgnoreCase("ana@ccc.ufcg.edu.br")).thenReturn(Optional.of(user));
        when(userRepository.findByEmailIgnoreCase("naoexiste@ccc.ufcg.edu.br")).thenReturn(Optional.empty());

        final ForgotPasswordResponse res = authService.requestPasswordReset(
                new ForgotPasswordRequest("ana@ccc.ufcg.edu.br"));
        assertTrue(res.demoMode());
        assertNotNull(res.resetToken());
        assertTrue(res.resetUrl().contains(res.resetToken()));

        assertThrows(ResourceNotFoundException.class,
                () -> authService.requestPasswordReset(new ForgotPasswordRequest("naoexiste@ccc.ufcg.edu.br")));
    }

    @Test
    void shouldResetPasswordWhenTokenIsValidAndRejectExpiredOrUsedToken() {
        final User user = new User("ana@ccc.ufcg.edu.br", "oldHash", "Ana", "Ana", null, UserRole.USER);
        final PasswordResetToken valid = new PasswordResetToken(
                user, "tok-valid", LocalDateTime.now().plusMinutes(15));
        when(tokenRepository.findByToken("tok-valid")).thenReturn(Optional.of(valid));

        authService.resetPassword(new ResetPasswordRequest("tok-valid", "NovaSenha@1"));
        assertTrue(valid.isUsed());
        assertTrue(passwordEncoder.matches("NovaSenha@1", user.getPasswordHash()));
        verify(userRepository).save(user);

        assertThrows(BusinessException.class,
                () -> authService.resetPassword(new ResetPasswordRequest("tok-valid", "Outra@123")));

        final PasswordResetToken expired = new PasswordResetToken(
                user, "tok-exp", LocalDateTime.now().minusMinutes(1));
        when(tokenRepository.findByToken("tok-exp")).thenReturn(Optional.of(expired));
        assertFalse(expired.isUsed());
        assertThrows(BusinessException.class,
                () -> authService.resetPassword(new ResetPasswordRequest("tok-exp", "Outra@123")));

        when(tokenRepository.findByToken("tok-unknown")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class,
                () -> authService.resetPassword(new ResetPasswordRequest("tok-unknown", "Outra@123")));
    }

    @Test
    void shouldRejectUnknownEmailOnLoginAndRegisterWithNullRegistration() {
        when(userRepository.findByEmailIgnoreCase("missing@ufcg.edu.br")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class,
                () -> authService.login(new LoginRequest("missing@ufcg.edu.br", "123456")));

        when(userRepository.existsByEmailIgnoreCase("maria@ccc.ufcg.edu.br")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            final User u = inv.getArgument(0);
            u.setId(22L);
            return u;
        });
        final AuthResponse res = authService.register(
                new RegisterRequest("Maria Clara", "maria@ccc.ufcg.edu.br", "Senha@123", null));
        assertEquals("Maria", res.user().firstName());
    }

    @Test
    void shouldSendResetEmailWhenNotInDemoMode(@Mock final JavaMailSender mailSender) {
        final AuthService smtpAuthService = new AuthService(
                userRepository,
                tokenRepository,
                passwordEncoder,
                jwtService,
                mailSender,
                false,
                "noreply@cuida.ufcg.edu.br",
                "http://localhost:5173"
        );
        final User user = new User("ana@ccc.ufcg.edu.br", "h", "Ana", "Ana", null, UserRole.USER);
        when(userRepository.findByEmailIgnoreCase("ana@ccc.ufcg.edu.br")).thenReturn(Optional.of(user));

        final ForgotPasswordResponse res = smtpAuthService.requestPasswordReset(
                new ForgotPasswordRequest("ana@ccc.ufcg.edu.br"));
        assertFalse(res.demoMode());
        final ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertEquals("ana@ccc.ufcg.edu.br", captor.getValue().getTo()[0]);
        assertEquals("noreply@cuida.ufcg.edu.br", captor.getValue().getFrom());
        assertTrue(captor.getValue().getText().contains("http://localhost:5173/login?resetToken="));

        org.mockito.Mockito.doThrow(new MailSendException("SMTP down"))
                .when(mailSender).send(any(SimpleMailMessage.class));
        assertThrows(BusinessException.class,
                () -> smtpAuthService.requestPasswordReset(new ForgotPasswordRequest("ana@ccc.ufcg.edu.br")));
    }
}
