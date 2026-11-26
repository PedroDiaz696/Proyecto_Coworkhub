package com.campuslands.coworkhub.business.service.impl;

import com.campuslands.coworkhub.business.service.AuthService;
import com.campuslands.coworkhub.persistence.entity.Member;
import com.campuslands.coworkhub.persistence.entity.UserAccount;
import com.campuslands.coworkhub.persistence.repository.MemberRepository;
import com.campuslands.coworkhub.persistence.repository.UserAccountRepository;
import com.campuslands.coworkhub.presentation.dto.request.LoginRequest;
import com.campuslands.coworkhub.presentation.dto.response.LoginResponse;
import com.campuslands.coworkhub.presentation.dto.response.ProfileResponse;
import com.campuslands.coworkhub.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository accounts;
    private final MemberRepository members;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserAccountRepository accounts, MemberRepository members,
                           PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.accounts = accounts;
        this.members = members;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        //matches compara la clave escrita con la encriptada
        UserAccount account = accounts.findByUsername(request.usuario())
                .filter(a -> passwordEncoder.matches(request.contrasena(), a.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Usuario o contrasena incorrectos"));
        return new LoginResponse(jwtService.createToken(account), "Bearer", jwtService.expirationSeconds());
    }

    @Override
    public ProfileResponse profile(String username) {
        UserAccount account = accounts.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("La cuenta ya no existe"));
        Long memberId = members.findByUserAccountUsername(username).map(Member::getId).orElse(null);
        return new ProfileResponse(account.getUsername(), account.getRole(), memberId);
    }
}
