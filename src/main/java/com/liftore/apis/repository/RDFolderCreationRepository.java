package com.liftore.apis.repository;

import com.liftore.apis.entity.RDFolderCreation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RDFolderCreationRepository extends JpaRepository<RDFolderCreation, Long> {

}