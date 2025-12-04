package com.liftore.apis.dashboard.sellerUser.serviceimpl;

import com.liftore.apis.dashboard.sellerUser.repository.RDSellerUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RDSellerDetailsService implements UserDetailsService {

    private final RDSellerUserRepository sellerUserRepository;

    public RDSellerDetailsService(RDSellerUserRepository sellerUserRepository) {
        this.sellerUserRepository = sellerUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return sellerUserRepository.findByEmail(email).orElse(null);
    }
}
