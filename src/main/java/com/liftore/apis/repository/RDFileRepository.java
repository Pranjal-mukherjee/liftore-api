package com.liftore.apis.repository;

import com.liftore.apis.entity.RDFile;
import com.liftore.apis.enums.RDFileType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RDFileRepository extends JpaRepository<RDFile,Long> {
    RDFile findByUrl(String uri);
    RDFile findByName(String fileName);
    List<RDFile> findByNameIn(List<String> fileNameList);
    Page<RDFile> findAllByFileType(RDFileType type, Pageable pageable);
}
