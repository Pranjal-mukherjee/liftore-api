package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDTheme;
import jakarta.persistence.*;

import java.util.List;


@Entity
@Table(name = "rdes_partner_detail")
public class RDPartnerDetail extends RDBaseEntity {

    @Column(columnDefinition = "VARCHAR(765)")
    private String title;

    @Column(columnDefinition = "VARCHAR(1275)")
    private String partnerTagLine;

    @Column(columnDefinition = "TEXT")
    private String partnerDescription;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logo_id")
    private RDFile logo;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hero_bg_id")
    private RDFile heroBg;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hero_mobile_bg_id")
    private RDFile heroMobileBg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RDTheme theme;
    private String googleAnalyticsKey;

    private String partnerWebsiteUrl;

    @Column(columnDefinition = "TEXT")
    private String customDescription;

    private String contactNumbers;
    private String mail;
    private String facebook;
    private String twitter;
    private String instagram;
    private String linkedin;

    @ManyToOne
    @JoinColumn(name = "css_file_id")
    private RDFile cssFile;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", referencedColumnName = "id")
    private RDPartner partner;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinTable(name = "rdes_partner_detail_layout",
            joinColumns = {@JoinColumn(name = "partner_detail_id")}, inverseJoinColumns = @JoinColumn(name = "page_layout_id"))
    private List<RDPartnerPageLayout> partnerPageLayouts;
    private String apiSecret;
    private String partnerSSOWebsiteUrl;
    private String partnerCMSUrl;
    private String signInButtonText;
    private boolean isSSOEnabled = false;

    @ManyToOne
    @JoinColumn(name = "favicon_id")
    private RDFile favicon;

    @Lob
    private String headerData;
    @Lob
    private String bodyData;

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

    public RDFile getLogo() {
        return logo;
    }

    public void setLogo(RDFile logo) {
        this.logo = logo;
    }

    public RDFile getHeroBg() {
        return heroBg;
    }

    public void setHeroBg(RDFile heroBg) {
        this.heroBg = heroBg;
    }

    public RDFile getHeroMobileBg() {
        return heroMobileBg;
    }

    public void setHeroMobileBg(RDFile heroMobileBg) {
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

    public RDPartner getPartner() {
        return partner;
    }

    public void setPartner(RDPartner partner) {
        this.partner = partner;
    }

    public List<RDPartnerPageLayout> getPartnerPageLayouts() {
        return partnerPageLayouts;
    }

    public void setPartnerPageLayouts(List<RDPartnerPageLayout> pageLayouts) {
        this.partnerPageLayouts = pageLayouts;
    }

    public String getCustomDescription() {
        return customDescription;
    }

    public void setCustomDescription(String customDescription) {
        this.customDescription = customDescription;
    }


    public RDFile getCssFile() {
        return cssFile;
    }

    public void setCssFile(RDFile cssFile) {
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

    public boolean isSSOEnabled() {
        return isSSOEnabled;
    }

    public void setSSOEnabled(boolean ssoEnabled) {
        isSSOEnabled = ssoEnabled;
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

    public RDFile getFavicon() {
        return favicon;
    }

    public void setFavicon(RDFile favicon) {
        this.favicon = favicon;
    }
}