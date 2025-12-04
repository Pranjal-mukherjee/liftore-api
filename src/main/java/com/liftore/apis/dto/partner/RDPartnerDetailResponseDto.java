package com.liftore.apis.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.enums.RDTheme;

import java.util.List;

public class RDPartnerDetailResponseDto {
    private Long id;
    private String title;
    private String partnerTagLine;
    private String partnerDescription;
    private RDFileDto logo;
    private RDFileDto heroBg;
    private RDFileDto heroMobileBg;
    private RDTheme theme;
    private String googleAnalyticsKey;
    private String partnerWebsiteUrl;
    private String contactNumbers;
    private String mail;
    private String facebook;
    private String twitter;
    private String instagram;
    private String linkedin;
    private String customDescription;
    private RDFileDto cssFile;
    private List<RDPartnerPageLayoutResponseDto> partnerPageLayouts;
    private String apiSecret;
    private String partnerSSOWebsiteUrl;
    private String partnerCMSUrl;
    private String signInButtonText;

    private boolean isSSOEnabled;

    private String headerData;
    private String bodyData;
    private RDFileDto favicon;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPartnerTagLine() {
        return partnerTagLine;
    }

    public void setPartnerTagLine(String partnerTagLine) {
        this.partnerTagLine = partnerTagLine;
    }

    public String getPartnerDescription() {
        return partnerDescription;
    }

    public void setPartnerDescription(String partnerDescription) {
        this.partnerDescription = partnerDescription;
    }

    public RDFileDto getLogo() {
        return logo;
    }

    public void setLogo(RDFileDto logo) {
        this.logo = logo;
    }

    public RDFileDto getHeroBg() {
        return heroBg;
    }

    public void setHeroBg(RDFileDto heroBg) {
        this.heroBg = heroBg;
    }

    public RDFileDto getHeroMobileBg() {
        return heroMobileBg;
    }

    public void setHeroMobileBg(RDFileDto heroMobileBg) {
        this.heroMobileBg = heroMobileBg;
    }

    public RDTheme getTheme() {
        return theme;
    }

    public void setTheme(RDTheme theme) {
        this.theme = theme;
    }

    public String getGoogleAnalyticsKey() {
        return googleAnalyticsKey;
    }

    public void setGoogleAnalyticsKey(String googleAnalyticsKey) {
        this.googleAnalyticsKey = googleAnalyticsKey;
    }

    public String getPartnerWebsiteUrl() {
        return partnerWebsiteUrl;
    }

    public void setPartnerWebsiteUrl(String partnerWebsiteUrl) {
        this.partnerWebsiteUrl = partnerWebsiteUrl;
    }

    public String getContactNumbers() {
        return contactNumbers;
    }

    public void setContactNumbers(String contactNumbers) {
        this.contactNumbers = contactNumbers;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getFacebook() {
        return facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getTwitter() {
        return twitter;
    }

    public void setTwitter(String twitter) {
        this.twitter = twitter;
    }

    public String getInstagram() {
        return instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public List<RDPartnerPageLayoutResponseDto> getPartnerPageLayouts() {
        return partnerPageLayouts;
    }

    public void setPartnerPageLayouts(List<RDPartnerPageLayoutResponseDto> partnerPageLayouts) {
        this.partnerPageLayouts = partnerPageLayouts;
    }

    public String getCustomDescription() {
        return customDescription;
    }

    public void setCustomDescription(String customDescription) {
        this.customDescription = customDescription;
    }

    public RDFileDto getCssFile() {
        return cssFile;
    }

    public void setCssFile(RDFileDto cssFile) {
        this.cssFile = cssFile;
    }

    public String getApiSecret() {
        return apiSecret;
    }

    public void setApiSecret(String apiSecret) {
        this.apiSecret = apiSecret;
    }

    public String getPartnerSSOWebsiteUrl() {
        return partnerSSOWebsiteUrl;
    }

    public void setPartnerSSOWebsiteUrl(String partnerSSOWebsiteUrl) {
        this.partnerSSOWebsiteUrl = partnerSSOWebsiteUrl;
    }

    public String getPartnerCMSUrl() {
        return partnerCMSUrl;
    }

    public void setPartnerCMSUrl(String partnerCMSUrl) {
        this.partnerCMSUrl = partnerCMSUrl;
    }

    public String getSignInButtonText() {
        return signInButtonText;
    }

    public void setSignInButtonText(String signInButtonText) {
        this.signInButtonText = signInButtonText;
    }

    @JsonProperty("isSSOEnabled")
    public boolean isSSOEnabled() {
        return isSSOEnabled;
    }

    public void setSSOEnabled(boolean SSOEnabled) {
        isSSOEnabled = SSOEnabled;
    }

    public String getHeaderData() {
        return headerData;
    }

    public void setHeaderData(String headerData) {
        this.headerData = headerData;
    }

    public String getBodyData() {
        return bodyData;
    }

    public void setBodyData(String bodyData) {
        this.bodyData = bodyData;
    }

    public RDFileDto getFavicon() {
        return favicon;
    }

    public void setFavicon(RDFileDto favicon) {
        this.favicon = favicon;
    }
}