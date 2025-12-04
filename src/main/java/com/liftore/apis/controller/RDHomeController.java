package com.liftore.apis.controller;

import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.service.IRDSSOAuthenticationService;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.service.IRDFileService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Hidden
@Controller
public class RDHomeController {
    @Autowired
    private IRDFileService fileService;
    @Autowired
    private DataConverter dataConverter;

    @Autowired
    private IRDSSOAuthenticationService authenticationService;

    @ResponseBody
    @RequestMapping("/")
    public String welcome() {
        return "<div style='text-align: center;'>" +
                "<h1 style='color: #800080;'>\uD83C\uDF1F Welcome to Liftore - Your Ultimate E-commerce API Server! \uD83D\uDED2</h1>" +
                "<p style='font-size: 18px; line-height: 1.6; color: #555;'>" +
                "This is an API website that is currently under development. " +
                "For updates and to explore our actual website. <br> Please visit <br>" +
                "<a href='https://dev.liftore.com/' style='color: #800080; text-decoration: none;'>" +
                "Liftore</a>.</p>" +
                "Check <a href='/swagger-ui/index.html' style='color: #800080; text-decoration: none;'>" +
                "Swagger APIs</a>.</p>" +
                "<p style='font-size: 16px; color: #888;'>Thank you for your interest in Liftore!</p>" +
                "</div>";
    }

    @ResponseBody
    @RequestMapping(method = RequestMethod.POST, value = "/files", consumes = "multipart/form-data")
    public RDFileDto save(@RequestParam MultipartFile file) {
        return dataConverter.convertToDto(fileService.save(file), RDFileDto.class);
    }

    @GetMapping("/api/v1/public/sso-testing-page")
    public String ssoTestingPage() {
        return "sso-testing";
    }


    @GetMapping("/api/v1/public/sso-redirect")
    public String ssoRedirectPage(Model model, HttpServletRequest request) {
        RDAuthenticationResponse response = authenticationService.validateAndTokenGeneration(request);
        return "redirect:/api/v1/public/sso-redirect-page";
    }

    @GetMapping("/api/v1/public/sso-redirect-page")
    public String ssoRedirectPage2(Model model) {
        model.addAttribute("response", "You are now logged in!");
        return "sso-redirect";
    }
}
