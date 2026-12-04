package br.edu.ufcg.cuida.service;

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
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servico responsavel por cadastro, login e recuperacao de senha institucional (RF-01, RF-11).
 */
@Service
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private static final Pattern INSTITUTIONAL_EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+ufcg\\.edu\\.br$");
    private static final int RESET_TOKEN_TTL_MINUTES = 30;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    private final boolean demoMode;
    private final String mailFrom;
    private final String frontendUrl;

    @Autowired
    public AuthService(
            final UserRepository userRepository,
            final PasswordResetTokenRepository tokenRepository,
            final PasswordEncoder passwordEncoder,
            final JwtService jwtService,
            @Autowired(required = false) final JavaMailSender mailSender,
            @Value("${app.mail.demo-mode:true}") final boolean demoMode,
            @Value("${app.mail.from:noreply@cuida.ufcg.edu.br}") final String mailFrom,
            @Value("${app.frontend.url:http://localhost:5173}") final String frontendUrl
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
        this.demoMode = demoMode;
        this.mailFrom = mailFrom;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public AuthResponse register(final RegisterRequest request) {
        final String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (!INSTITUTIONAL_EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new BusinessException("Informe um e-mail institucional válido (@*.ufcg.edu.br).");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("Já existe uma conta cadastrada com este e-mail institucional.");
        }

        final String trimmedFullName = request.fullName().trim();
        final String firstName = extractFirstName(trimmedFullName);
        final String registration = request.registrationNumber() == null
                ? null
                : request.registrationNumber().trim();

        final User user = new User(
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                firstName,
                trimmedFullName,
                registration,
                UserRole.USER
        );
        final User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(final LoginRequest request) {
        final String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        final User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BusinessException("E-mail institucional ou senha inválidos."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("E-mail institucional ou senha inválidos.");
        }
        return buildAuthResponse(user);
    }

    @Transactional
    public ForgotPasswordResponse requestPasswordReset(final ForgotPasswordRequest request) {
        final String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        final User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nenhuma conta encontrada para o e-mail institucional informado."));

        final String token = UUID.randomUUID().toString();
        final PasswordResetToken resetToken = new PasswordResetToken(
                user,
                token,
                LocalDateTime.now().plusMinutes(RESET_TOKEN_TTL_MINUTES)
        );
        tokenRepository.save(resetToken);

        final String resetUrl = frontendUrl + "/login?resetToken=" + token;
        if (demoMode) {
            LOGGER.info("Link de redefinicao (modo demonstracao) para {}: {}", normalizedEmail, resetUrl);
            return new ForgotPasswordResponse(
                    "Link de redefinição gerado em modo demonstração. Utilize o botão abaixo para criar nova senha.",
                    true,
                    token,
                    resetUrl
            );
        }

        sendResetEmail(normalizedEmail, resetUrl);
        return new ForgotPasswordResponse(
                "Instruções de redefinição enviadas para o seu e-mail institucional.",
                false,
                null,
                null
        );
    }

    @Transactional
    public void resetPassword(final ResetPasswordRequest request) {
        final PasswordResetToken resetToken = tokenRepository.findByToken(request.token().trim())
                .orElseThrow(() -> new BusinessException("Token de redefinição inválido."));

        if (resetToken.isUsed()) {
            throw new BusinessException("Este token de redefinição já foi utilizado.");
        }
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Este token de redefinição expirou. Solicite um novo.");
        }

        final User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    private void sendResetEmail(final String recipient, final String resetUrl) {
        if (mailSender == null) {
            throw new BusinessException("Serviço de envio de e-mail não configurado.");
        }
        try {
            final SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailFrom);
            mail.setTo(recipient);
            mail.setSubject("UFCG Cuida - Redefinição de senha");
            mail.setText("Acesse o link para redefinir sua senha (válido por 30 minutos): " + resetUrl);
            mailSender.send(mail);
        } catch (MailException ex) {
            throw new BusinessException("Não foi possível enviar o e-mail de redefinição no momento.", ex);
        }
    }

    private AuthResponse buildAuthResponse(final User user) {
        final String token = jwtService.generateToken(user);
        final var profile = new AuthResponse.UserProfileDto(
                user.getId(),
                user.getFirstName(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getRole().getLabel()
        );
        return new AuthResponse(token, profile);
    }

    private String extractFirstName(final String fullName) {
        final String[] parts = fullName.split("\\s+");
        return parts[0];
    }
}
