package com.liftore.apis.payment.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.enums.RDProductStatus;
import com.razorpay.RazorpayException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Tag(name = "Order")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@Controller
@RequestMapping("/api/v1")
public class RDOrderController {

    private final IRDOrderService orderService;

    public RDOrderController(IRDOrderService orderService) {
        this.orderService = orderService;
    }

    @ResponseBody
    @GetMapping("/secure/orders/user")
    public ResponseEntity<List<RDOrderResponseDto>> userOrderd() {
        return ResponseEntity.ok(orderService.userOrders());
    }

    @ResponseBody
    @PostMapping("/secure/orders/user/place-order")
    public ResponseEntity<String> placeOrder(HttpServletRequest request, @RequestParam String paymentType, @RequestParam Long addressId) {
        return ResponseEntity.ok(orderService.placeOrder(request, paymentType, addressId));
    }

    @ResponseBody
    @PostMapping("/secure/orders/user/cancel-order")
    public ResponseEntity<String> cancelOrder(@RequestParam Long id) {
        if (orderService.cancelOrder(id)) {
            return ResponseEntity.ok("success");
        }
        return new ResponseEntity<>("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ResponseBody
    @GetMapping("/admin/orders")
    public ResponseEntity<Page<RDAllOrderResponseDto>> findAllOrders(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size, @RequestParam(required = false) RDProductStatus status) {
        return ResponseEntity.ok(orderService.findAllOrder(pageNo, size,status));
    }

    @ResponseBody
    @GetMapping("/admin/orders/data/{orderId}")
    public ResponseEntity<RDFinalOrderDto> findOrderDetailsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.findByOrderDetailsById(orderId));
    }

    @ResponseBody
    @PatchMapping("/admin/orders/{orderId}/{itemId}")
    public ResponseEntity<String> updateShipmentStatus(@PathVariable Long itemId, @Valid @RequestBody RDShipmentStatusRequestDto shipmentStatusRequestDto) {
        return ResponseEntity.ok(orderService.updateShippingItemStatus(itemId, shipmentStatusRequestDto));
    }

    @ResponseBody
    @PatchMapping("/admin/orders/{orderId}")
    public ResponseEntity<String> updateOrderStatus(@PathVariable String orderId, @Valid @RequestBody RDOrderStatusRequestDto orderStatusRequestDto) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, orderStatusRequestDto));
    }

    @ResponseBody
    @PostMapping("/admin/orders/{shippingId}")
    public ResponseEntity<String> getPlaceOrderStatus(@PathVariable String shippingId, @RequestParam(required = false) Instant pickupDateTime) throws RazorpayException, JsonProcessingException {
        JSONObject jsonObject = orderService.createDeliveryServiceOrder(shippingId,pickupDateTime);
        return ResponseEntity.ok(jsonObject.toString());
    }

    @ResponseBody
    @PostMapping("/admin/order/return-order/{shippingId}")
    public ResponseEntity<String> returnOrder(@PathVariable String shippingId, @RequestParam(required = false) Instant pickupDateTime){
        JSONObject jsonObject = orderService.returnOrExchangeOrder(shippingId,pickupDateTime);
        return ResponseEntity.ok(jsonObject.toString());
    }
}
