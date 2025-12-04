package com.liftore.apis.repository;

import com.liftore.apis.entity.RDPageElement;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RDPageElementRepository extends JpaRepository<RDPageElement, Long> {
    Optional<RDPageElement> findByPartnerAndThemeAndPageAndSection(String partnerName, RDTheme theme, RDPage page, RDSection section);
}
