package com.liftore.apis.payment.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDConfigName;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.dto.RDRazorPayRequestDto;
import com.liftore.apis.payment.order.IRDOrderService;
import com.liftore.apis.payment.order.RDFinalOrderDto;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.payment.service.IRDPaymentService;
import com.liftore.apis.service.IRDConfigService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDPaymentService implements IRDPaymentService {
    @Value("${payment.callback.redirect.path}")
    private String PAYMENT_CALLBACK_REDIRECT_PATH;

    @Value("${payment.cancel.redirect.path}")
    private String PAYMENT_CANCEL_REDIRECT_PATH;

    @Value("${access.key.razorpay}")
    private String ACCESS_KEY_RAZORPAY;

    private final IRDOrderService orderService;
    private final IRDConfigService configService;

    public RDPaymentService(IRDOrderService orderService, IRDConfigService configService) {
        this.orderService = orderService;
        this.configService = configService;
    }

    @Override
    public RDRazorPayRequestDto getPaymentDetailsByOrderId(String orderId) {
        Optional<RDOrder> order = orderService.findByOrderIdAndPaymentStatusAndOrderStatus(orderId, RDPaymentStatus.PENDING, RDProductStatus.PAYMENT_PENDING);
        if (order.isEmpty()) {
            throw new RDBaseException("Order not found", HttpStatus.NOT_FOUND.value());
        }
        return getRazorPayPaymentOptionsDto(order.get());
    }

    @Override
    public RDFinalOrderDto verifyPayment(HttpServletRequest request) {
        String orderId = request.getParameter("orderId");
        String paymentId = request.getParameter("paymentId");
        if (CommonUtils.isValidString(orderId) && CommonUtils.isValidString(paymentId)) {
            RDFinalOrderDto orderDto = orderService.findByOrderDetailsByIdAndPaymentId(orderId, paymentId);
//            if (orderDto.getOrderStatus() == RDProductStatus.PAYMENT_CONFIRMED) {
//                throw new RDBaseException("Amount already paid", HttpStatus.BAD_REQUEST.value());
//            }
            return orderDto;
        }
        throw new RDBaseException("Invalid OrderId or Payment Id", HttpStatus.BAD_REQUEST.value());
    }

    public RDRazorPayRequestDto getRazorPayPaymentOptionsDto(RDOrder order) {
        RDUser user = order.getUser();
        Double amount = order.getTotalAmount() * 100;
        amount = CommonUtils.roundDecimals(amount);

        String currency = configService.getConfig(order.getPartner(), RDConfigName.GET_SHOP_PAYMENT_CURRENCY, "INR");

        RDRazorPayRequestDto optionRequest = new RDRazorPayRequestDto();
        optionRequest.setKey(this.ACCESS_KEY_RAZORPAY);
        optionRequest.setAmount(amount);
        optionRequest.setCurrency(currency);
        optionRequest.setName("Order Payment");
        optionRequest.setOrderId(order.getOrderId());
        optionRequest.setRequestDomain(order.getRequestDomain() + PAYMENT_CALLBACK_REDIRECT_PATH);
        optionRequest.setCancelDomain(order.getRequestDomain() + PAYMENT_CANCEL_REDIRECT_PATH);

        // Prefill Details
        RDRazorPayRequestDto.RDRazorPayPrefill prefill = new RDRazorPayRequestDto.RDRazorPayPrefill();
        prefill.setName(user.formatFullName());
        if (user.getEmail() != null) {
            prefill.setEmail(user.getEmail());
        }
        prefill.setContact(user.getUsername());
        optionRequest.setPrefill(prefill);

        // Theme Customization
        RDRazorPayRequestDto.RDRazorPayTheme theme = new RDRazorPayRequestDto.RDRazorPayTheme();
        theme.setColor("#3399cc");
        optionRequest.setTheme(theme);
        return optionRequest;
    }
}