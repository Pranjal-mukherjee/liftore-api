package com.liftore.apis.dashboard.publisheruser.serviceimpl;

import com.liftore.apis.dashboard.publisheruser.repository.RDPartnerUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RDPartnerDetailsService implements UserDetailsService {
    private final RDPartnerUserRepository partnerUserRepository;

    public RDPartnerDetailsService(RDPartnerUserRepository partnerUserRepository) {
        this.partnerUserRepository = partnerUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return partnerUserRepository.findByEmail(username).orElse(null);
    }
}
