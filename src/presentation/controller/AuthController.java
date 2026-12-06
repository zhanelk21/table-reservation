package presentation.controller;

import application.dto.UserDto;
import application.service.AuthService;
import domain.exception.AuthException;

/** Кіру/тіркелу: интерфейстен келген сұрауды AuthService-ке жібереді, нәтижесін DTO-ға айналдырады. */
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public UserDto login(String login, String password) throws AuthException {
        return DtoMapper.toDto(auth.login(login, password));
    }

    public UserDto register(String login, String password, String fullName, String phone) throws AuthException {
        return DtoMapper.toDto(auth.register(login, password, fullName, phone));
    }
}
