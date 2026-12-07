package com.ralek.e_shop.user;

import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.InvalidRequestException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import com.ralek.e_shop.user.dto.ChangeEmailRequest;
import com.ralek.e_shop.user.dto.ChangePasswordRequest;
import com.ralek.e_shop.user.dto.ShopUserRequest;
import com.ralek.e_shop.user.dto.ShopUserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ShopUserService {

    private final ShopUserRepository shopUserRepository;
    private final UserAddressRepository userAddressesRepository;
    private final PasswordEncoder passwordEncoder;

    public ShopUserService(ShopUserRepository shopUserRepository, UserAddressRepository userAddressesRepository,
                           PasswordEncoder passwordEncoder) {
        this.shopUserRepository = shopUserRepository;
        this.userAddressesRepository = userAddressesRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ShopUserResponse register(ShopUserRequest request) {

        String email = request.email().trim().toLowerCase();

        if (shopUserRepository.existsByEmail(email)) {
            throw new ConflictException("Email %s is already in use".formatted(email));
        }

        ShopUser user = new ShopUser(email, passwordEncoder.encode(request.password()), Role.ROLE_USER, true);
        return toResponse(shopUserRepository.save(user));
    }

    public ShopUserResponse getUser(Long id) {
        return toResponse(getUserByIdOrThrow(id));
    }

    @Transactional
    public void deleteUserById(Long id) {

        ShopUser user = getUserByIdOrThrow(id);
        shopUserRepository.delete(user);
    }

    @Transactional
    public void deleteUserByEmail(String email) {

        ShopUser user = getUserByEmailOrThrow(email);
        shopUserRepository.delete(user);
    }

    @Transactional
    public ShopUserResponse enableUser(Long id) {

        ShopUser user = getUserByIdOrThrow(id);
        user.enable();
        return toResponse(user);
    }

    @Transactional
    public ShopUserResponse disableUser(Long id) {

        ShopUser user = getUserByIdOrThrow(id);
        user.disable();
        return toResponse(user);
    }

    @Transactional
    public ShopUserResponse changeEmail(Long id, ChangeEmailRequest request) {

        String email = request.email().trim().toLowerCase();
        if (shopUserRepository.existsByEmailAndIdNot(email, id)) throw new ConflictException(
                "User with %s already exists".formatted(request.email()));

        ShopUser user = getUserByIdOrThrow(id);
        user.changeEmail(email);
        return toResponse(user);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {

        ShopUser user = getUserByIdOrThrow(id);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("Current password is wrong");
        }
        user.changePassword(passwordEncoder.encode(request.newPassword()));
    }

    private ShopUser getUserByIdOrThrow(Long id) {

        return shopUserRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User with id: [%d] not found"
                        .formatted(id)));
    }

    private ShopUser getUserByEmailOrThrow(String email) {

        String emailLower = email.trim().toLowerCase();
        return shopUserRepository.findByEmail(emailLower).orElseThrow(
                () -> new ResourceNotFoundException("User with email: [%s] not found"
                        .formatted(emailLower)));
    }

    private ShopUserResponse toResponse(ShopUser user) {

        return new ShopUserResponse(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
    }


}

