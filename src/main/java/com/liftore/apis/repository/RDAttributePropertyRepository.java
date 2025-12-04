package com.liftore.apis.repository;

import com.liftore.apis.entity.RDAttributeProperty;
import com.liftore.apis.enums.RDFilterAttributeProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDAttributePropertyRepository extends JpaRepository<RDAttributeProperty, Long> {
    @Query("SELECT rap FROM RDAttributeProperty rap WHERE rap.attribute.name =:name AND rap.type = :type")
    List<RDAttributeProperty> findAllByNameAndType(String name, RDFilterAttributeProperty type);

    List<RDAttributeProperty> findAllByAttributeName(String name);


    Optional<RDAttributeProperty> findByName(String color);

}
