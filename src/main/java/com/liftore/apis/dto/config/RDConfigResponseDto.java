package com.liftore.apis.dto.config;

public class RDConfigResponseDto {
    private Long id;
    private String partner;
    private RDConfigKeyResponseDto configKey;
    private String value;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDConfigKeyResponseDto getConfigKey() {
        return configKey;
    }

    public void setConfigKey(RDConfigKeyResponseDto configKey) {
        this.configKey = configKey;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
