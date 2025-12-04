package com.liftore.apis.serviceimpl;

import com.liftore.apis.repository.RDAdminRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RDAdminDetailsService implements UserDetailsService {

    private final RDAdminRepository adminRepository;

    public RDAdminDetailsService(RDAdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return adminRepository.findByEmail(email).orElse(null);
    }
}