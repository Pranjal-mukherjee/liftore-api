package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.repository.RDUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RDUserDetailsService implements UserDetailsService {

    private final RDUserRepository userRepository;
    private final RDHeaderService headerService;

    public RDUserDetailsService(RDUserRepository userRepository, RDHeaderService headerService) {
        this.userRepository = userRepository;
        this.headerService = headerService;
    }

    @Override
    public UserDetails loadUserByUsername(String mobileNumber) throws UsernameNotFoundException {
        String partner = headerService.getPartner(true);
        if (partner == null) return null;
        return userRepository.findByVerifiedMobileNumberAndPartner(mobileNumber, partner).orElse(null);
    }

    public UserDetails loadUserByUsername(String mobileNumber, Object partner) {
        if (partner == null) {
            partner = headerService.getPartner(true);
        }
        return userRepository.findByVerifiedMobileNumberAndPartner(mobileNumber, partner.toString()).orElse(null);
    }
}