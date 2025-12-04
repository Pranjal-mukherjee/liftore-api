package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_config_key")
public class RDConfigKey extends RDBaseEntity {
    
    @Column(nullable = false, unique = true)
    private String name;
    private String description;
    private String groupName;
    
    @OneToMany(mappedBy = "configKey", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RDConfig> configs;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<RDConfig> getConfigs() {
        return configs;
    }

    public void setConfigs(List<RDConfig> configs) {
        this.configs = configs;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}