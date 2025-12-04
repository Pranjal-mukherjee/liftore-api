package com.liftore.apis.serviceimpl;

import com.liftore.apis.entity.RDAdmin;
import com.liftore.apis.repository.RDAdminRepository;
import com.liftore.apis.service.IRDAdminService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDAdminService implements IRDAdminService {

    private final RDAdminRepository adminRepository;

    public RDAdminService(RDAdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public List<RDAdmin> findAll() {
        return adminRepository.findAll();
    }

    @Override
    public Optional<RDAdmin> findById(Long id) {
        return adminRepository.findById(id);
    }

    @Override
    public RDAdmin save(RDAdmin admin) {
        return adminRepository.save(admin);
    }

    @Override
    public void deleteById(Long id) {
        adminRepository.deleteById(id);
    }

    @Override
    public Optional<RDAdmin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }
}