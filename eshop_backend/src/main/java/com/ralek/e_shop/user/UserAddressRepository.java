package com.ralek.e_shop.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    List<UserAddress> findAllByUser_Id(Long id);
    Optional<UserAddress> getByUser_IdAndDefaultAddressTrue(Long id);
    Optional<UserAddress> findByIdAndUserId(Long id, Long userId);
    List<UserAddress> findAllByUser_IdOrderByDefaultAddressDescIdAsc (Long userId);
}
