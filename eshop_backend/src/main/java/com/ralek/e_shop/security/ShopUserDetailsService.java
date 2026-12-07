package com.ralek.e_shop.security;

import com.ralek.e_shop.user.ShopUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ShopUserDetailsService implements UserDetailsService {

    private final ShopUserRepository shopUserRepository;

    public ShopUserDetailsService(ShopUserRepository shopUserRepository) {
        this.shopUserRepository = shopUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return shopUserRepository.findByEmail(email.trim().toLowerCase())
                .map(ShopUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}