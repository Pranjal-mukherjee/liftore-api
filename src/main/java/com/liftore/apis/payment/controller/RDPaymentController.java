package com.liftore.apis.payment.controller;

import com.liftore.apis.payment.dto.RDRazorPayRequestDto;
import com.liftore.apis.payment.order.RDFinalOrderDto;
import com.liftore.apis.payment.service.IRDPaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/v1")
public class RDPaymentController {
    private final IRDPaymentService paymentService;

    public RDPaymentController(IRDPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @ResponseBody
    @GetMapping("/payment/information")
    public String paymentCallback(@RequestParam String status) {
        return status;
    }

    @GetMapping("/payment/{orderId}")
    public String paymentPage(@PathVariable String orderId, Model model) {
        RDRazorPayRequestDto responseDto = paymentService.getPaymentDetailsByOrderId(orderId);
        // Convert DTO to JSON String explicitly
        String jsonString = new JSONObject(responseDto).toString();
        model.addAttribute("paymentData", jsonString);
        return "payment";
    }

    @ResponseBody
    @GetMapping("/secure/payment/verification")
    public ResponseEntity<RDFinalOrderDto> verifyPayment(HttpServletRequest request){
        return ResponseEntity.ok(paymentService.verifyPayment(request));
    }
}