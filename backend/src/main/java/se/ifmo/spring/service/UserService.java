package se.ifmo.spring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.ifmo.spring.dto.AuthResponse;
import se.ifmo.spring.dto.LoginRequest;
import se.ifmo.spring.dto.RegisterRequest;
import se.ifmo.spring.exception.InvalidCredentialsException;
import se.ifmo.spring.exception.UserAlreadyExistsException;
import se.ifmo.spring.exception.UserNotFoundException;
import se.ifmo.spring.model.User;
import se.ifmo.spring.repository.UserRepository;
import se.ifmo.spring.security.JwtService;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse registerUser(RegisterRequest registerRequest) {
        log.info("Попытка зарегистрировать пользователя с логином: {}", registerRequest.getLogin());

        if (userRepository.existsByLogin(registerRequest.getLogin())) {
            throw new UserAlreadyExistsException("Поользователь с логином %s уже существует"
                    .formatted(registerRequest.getLogin()));
        }

        User user = new User();
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setLogin(registerRequest.getLogin());

        User savedUser = userRepository.save(user);
        log.info("Пользователь успешно зарегистрирова с id: {}", savedUser.getId());

        String accessToken = jwtService.generateToken(savedUser);

        return new AuthResponse(accessToken);
    }

    public AuthResponse authenticateUser(LoginRequest loginRequest) {
        log.info("Попытка аутентификации пользователя с помощью логина: {}", loginRequest.getLogin());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getLogin(),
                            loginRequest.getPassword()
                    )
            );

            User user = getUserByLogin(loginRequest.getLogin());
            log.info("Пользователь с логином {} успешно аутентифицирован", user.getLogin());

            String accessToken = jwtService.generateToken(user);

            return new AuthResponse(accessToken);

        } catch (BadCredentialsException e) {
            log.warn("Ошибка аутетификации с логином: {}", loginRequest.getLogin());
            throw new InvalidCredentialsException(e.getMessage());
        }
    }

    public User getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new UserNotFoundException(login));
    }
}