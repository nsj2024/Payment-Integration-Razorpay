package com.payment.paymentIntegration.controller;

import com.payment.paymentIntegration.dto.RazorpayResponse;
import com.payment.paymentIntegration.entity.Orders;
import com.payment.paymentIntegration.service.OrderService;
import com.payment.paymentIntegration.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.hibernate.query.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.net.http.HttpClient;

@RestController
@RequestMapping("/payments")
@CrossOrigin("http://localhost:4200/")
@Tag(name = "Payments", description = "API for creating and managing payment links via Razorpay")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    @Operation(summary = "Create a payment link", description = "Creates a Razorpay payment link for the given order details")
    @ApiResponse(responseCode = "200", description = "Payment link created successfully", content = @Content(schema = @Schema(implementation = RazorpayResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid order data")
    public ResponseEntity<RazorpayResponse> createPaymentLink(
            @RequestBody Orders orders) {

        return ResponseEntity.status(HttpStatus.OK).body(paymentService.createPaymentLink(orders));
    }



}
