package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_config")
public class RDConfig extends RDBaseEntity {
    private String partner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_key_id", nullable = false)
    private RDConfigKey configKey;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String value;

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDConfigKey getConfigKey() {
        return configKey;
    }

    public void setConfigKey(RDConfigKey configKey) {
        this.configKey = configKey;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
