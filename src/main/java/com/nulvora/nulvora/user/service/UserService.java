package com.nulvora.nulvora.user.service;

import com.nulvora.nulvora.cart.service.CartService;
import com.nulvora.nulvora.helper.GlobalHelperService;
import com.nulvora.nulvora.user.dto.request.UserRequest;
import com.nulvora.nulvora.user.dto.request.UserSuperAdminRequest;
import com.nulvora.nulvora.user.dto.response.UserResponse;
import com.nulvora.nulvora.user.dto.response.UserSuperAdminResponse;
import com.nulvora.nulvora.user.entity.User;
import com.nulvora.nulvora.user.helper.UserHelper;
import com.nulvora.nulvora.user.mapper.UserMapper;
import com.nulvora.nulvora.user.repository.UserRepository;
import com.nulvora.nulvora.wishList.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserHelper userHelper;
    private final PasswordEncoder passwordEncoder;
    private final GlobalHelperService globalHelperService;
    private final CartService cartService;
    private final WishListService wishListService;


    // pegar logado
    public UserResponse getMe(){
        return userMapper.toUserResponse(globalHelperService.getLoggedUser());
    }

    // criar usuário (metodo para super admin)
    @Transactional
    public UserSuperAdminResponse createUser(UserSuperAdminRequest request){
        // verifica se ja existe usuario com o email enviado
        if (userHelper.existsByEmail(request.email())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nome de usuário ou email já está em uso"
            );
        }

        // cria o objeto
        User user = userMapper.toSuperEntity(request);

        // criptografa a senha
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        // salva
        User savedUser = userRepository.save(user);


        // cria um carrinho pro usuario
        cartService.createCartForUser(savedUser);

        // cria uma lista de desejtos pro usuario
        wishListService.createWishListForUser(savedUser);


        // retorna em formato de response
        return userMapper.toSuperUserResponse(savedUser);


    }




}
