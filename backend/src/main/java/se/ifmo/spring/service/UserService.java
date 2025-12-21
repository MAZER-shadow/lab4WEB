package se.ifmo.spring.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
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
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Mono<AuthResponse> registerUser(RegisterRequest registerRequest) {
        log.info("Попытка зарегистрировать пользователя с логином: {}", registerRequest.getLogin());

        return userRepository.existsByLogin(registerRequest.getLogin())
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new UserAlreadyExistsException(
                                "Пользователь с логином %s уже существует".formatted(registerRequest.getLogin())));
                    }

                    User user = new User();
                    user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
                    user.setLogin(registerRequest.getLogin());

                    return userRepository.save(user);
                })
                .map(savedUser -> {
                    log.info("Пользователь успешно зарегистрирован с id: {}", savedUser.getId());
                    String accessToken = jwtService.generateToken(savedUser);
                    return new AuthResponse(accessToken);
                });
    }

    public Mono<AuthResponse> authenticateUser(LoginRequest loginRequest) {
        log.info("Попытка аутентификации пользователя с помощью логина: {}", loginRequest.getLogin());

        return userRepository.findByLogin(loginRequest.getLogin())
                .switchIfEmpty(Mono.error(new InvalidCredentialsException("Неверный логин или пароль")))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
                        log.warn("Ошибка аутентификации с логином: {}", loginRequest.getLogin());
                        return Mono.error(new InvalidCredentialsException("Неверный логин или пароль"));
                    }

                    log.info("Пользователь с логином {} успешно аутентифицирован", user.getLogin());
                    String accessToken = jwtService.generateToken(user);
                    return Mono.just(new AuthResponse(accessToken));
                });
    }

    public Mono<User> getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .switchIfEmpty(Mono.error(new UserNotFoundException(login)));
    }

    public Mono<User> getUserById(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Пользователь не найден")));
    }
}