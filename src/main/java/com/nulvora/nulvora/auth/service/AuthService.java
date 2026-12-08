package com.nulvora.nulvora.auth.service;



import com.nulvora.nulvora.auth.dto.request.AuthRequest;
import com.nulvora.nulvora.auth.dto.response.TokenResponse;
import com.nulvora.nulvora.cart.service.CartService;
import com.nulvora.nulvora.jwt.JwtService;
import com.nulvora.nulvora.profile.service.ProfileService;
import com.nulvora.nulvora.refreshToken.dto.response.RotatedRefreshToken;
import com.nulvora.nulvora.refreshToken.service.RefreshTokenService;
import com.nulvora.nulvora.user.dto.request.UserRequest;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.user.entity.UserRole;
import com.nulvora.nulvora.user.mapper.UserMapper;
import com.nulvora.nulvora.user.repository.UserRepository;
import com.nulvora.nulvora.wishList.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;
    private final ProfileService profileService;
    private final CartService cartService;
    private final WishListService wishListService;


    // registro de usuario
    // registro de usuario
    @Transactional
    public TokenResponse register(UserRequest request) {

        String email = normalizeEmail(request.email());

        // verifica se o email ja foi usado
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email já cadastrado"
            );
        }

        User user = userMapper.toEntity(request);

        // criptografa a senha
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        // persiste o usuario primeiro
        User savedUser = userRepository.save(user);

        // cria um profile pro usuario
        profileService.createUserProfile(savedUser);

        // cria um carrinho pro usuario
        cartService.createCartForUser(savedUser);

        // cria uma lista de desejos pro usuario
        wishListService.createWishListForUser(savedUser);

        // gera o jwt
        return generateToken(savedUser);
    }


    public TokenResponse login(AuthRequest request) {
        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Email ou senha inválidos"
                        )
                );
        System.out.println(user.getLoginType());

        // verifica o tipo de login do usuario
        boolean allowed = switch (request.loginType()) {
            case CLIENT_TYPE -> true; // admin e super podem logar tambem com login de cliente
            case ADMIN_TYPE -> user.getRole() == UserRole.ADMIN;
            case SUPER_ADMIN_TYPE -> user.getRole() == UserRole.SUPER_ADMIN;
        };

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "credenciais inválidas"
            );
        }

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Email ou senha inválidos"
            );
        }

        return generateToken(user);
    }

    private TokenResponse generateToken(User user) {
        String accessToken = jwtService.generateAccessToken(
                user.getEmail(),
                user.getRole().name()
        );

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer"
        );
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
    }

    public TokenResponse refresh(String rawRefreshToken) {
        RotatedRefreshToken rotated =
                refreshTokenService.rotateRefreshToken(rawRefreshToken);

        String accessToken = jwtService.generateAccessToken(
                rotated.user().getEmail(),
                rotated.user().getRole().name()
        );

        return new TokenResponse(
                accessToken,
                rotated.rawToken(),
                "Bearer"
        );
    }



    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}