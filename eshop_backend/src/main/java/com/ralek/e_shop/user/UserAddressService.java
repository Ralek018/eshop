package com.ralek.e_shop.user;

import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import com.ralek.e_shop.user.dto.CreateUserAddressRequest;
import com.ralek.e_shop.user.dto.UpdateUserAddressRequest;
import com.ralek.e_shop.user.dto.UserAddressResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class UserAddressService {

    private final UserAddressRepository userAddressesRepository;
    private final ShopUserRepository shopUserRepository;

    public UserAddressService(UserAddressRepository userAddressesRepository, ShopUserRepository shopUserRepository) {
        this.userAddressesRepository = userAddressesRepository;
        this.shopUserRepository = shopUserRepository;
    }

    @Transactional
    public UserAddressResponse create(Long userId, CreateUserAddressRequest request){

        var user = lockUserOrThrow(userId);

        var list = userAddressesRepository.findAllByUser_Id(userId);

        if(isDuplicate(list,request.addressLine(),request.city())){
            throw new ConflictException("Address already added [%s]"
                    .formatted(request.addressLine()));
        }

        boolean makeDefault = request.defaultAddress() ||
                list.stream().noneMatch(UserAddress::isDefaultAddress);

        if(makeDefault) clearDefaultAddresses(list);


        UserAddress address = new UserAddress(user,request.label(),request.firstName(), request.lastName(),
               request.phoneNumber(), request.addressLine(), request.city(), request.postalCode(),
                request.country(), makeDefault);

        return toResponse(userAddressesRepository.save(address));
    }

    @Transactional
    public void setDefault(Long userId, Long addressId){

        lockUserOrThrow(userId);
        UserAddress address = getAddressOrThrow(addressId, userId);
        clearDefaultAddresses(userAddressesRepository.findAllByUser_Id(userId));
        address.changeDefault(true);
    }

    @Transactional
    public UserAddressResponse update(Long userId, Long addressId, UpdateUserAddressRequest request){

        var address = getAddressOrThrow(addressId,userId);

        var list = userAddressesRepository.findAllByUser_Id(userId).stream()
                .filter(a->!Objects.equals(a.getId(), addressId))
                .toList();

        if(isDuplicate(list,request.addressLine(),request.city())){

            throw new ConflictException("Address already added [%s]"
                    .formatted(request.addressLine()));
        }

        address.updateDetails(request.label(), request.firstName(), request.lastName(),
                request.phoneNumber(), request.addressLine(), request.city(), request.postalCode(),
                request.country());

        return toResponse(address);
    }

    @Transactional
    public void delete(Long userId, Long addressId){

        lockUserOrThrow(userId);
        UserAddress address = getAddressOrThrow(addressId,userId);
        userAddressesRepository.delete(address);
        userAddressesRepository.flush();

        if(address.isDefaultAddress()){
            userAddressesRepository.findAllByUser_IdOrderByDefaultAddressDescIdAsc(userId).stream()
                    .findFirst()
                    .ifPresent(a -> a.changeDefault(true));
        }
    }

    public List<UserAddressResponse> getAllAddressesForUser(Long userId) {

        return userAddressesRepository.findAllByUser_IdOrderByDefaultAddressDescIdAsc(userId).stream()
                .map(this::toResponse).toList();
    }

    private boolean isDuplicate(List<UserAddress> addresses, String addressLine, String city){

        String newAddressLine = ShopUtils.normalize(addressLine);
        String newCity = ShopUtils.normalize(city);

        return addresses.stream().anyMatch(a ->
                ShopUtils.normalize(a.getAddressLine()).equalsIgnoreCase(newAddressLine) &&
                ShopUtils.normalize(a.getCity()).equalsIgnoreCase(newCity));
    }


    private void clearDefaultAddresses(List<UserAddress> addresses){

        addresses.forEach(address -> address.changeDefault(false));
        userAddressesRepository.flush();
    }


    public UserAddressResponse getDefaultAddress(Long userId) {

        var defaultAddr = userAddressesRepository.getByUser_IdAndDefaultAddressTrue(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No default address found"));
        return toResponse(defaultAddr);
    }

    private ShopUser lockUserOrThrow(Long userId){

        return shopUserRepository.findByIdForUpdate(userId).orElseThrow(() ->
                new ResourceNotFoundException("User with id [%d] doesn't exist".formatted(userId)));
    }

    private UserAddress getAddressOrThrow(Long id, Long userId){

        return userAddressesRepository.findByIdAndUserId(id,userId).
                orElseThrow(() -> new ResourceNotFoundException("Address with id [%d] not found".formatted(id)));
    }

    private UserAddressResponse toResponse(UserAddress address) {

        return new UserAddressResponse(address.getId(), address.getUser().getId(), address.getLabel(),
                address.getFirstName(), address.getLastName(), address.getPhoneNumber(), address.getAddressLine(),
                address.getCity(), address.getPostalCode(), address.getCountry(), address.isDefaultAddress());
    }
}
