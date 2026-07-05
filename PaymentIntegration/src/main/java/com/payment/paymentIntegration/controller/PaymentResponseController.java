// PaymentResponseController.java
package com.payment.paymentIntegration.controller;

import com.payment.paymentIntegration.entity.PaymentResponse;
import com.payment.paymentIntegration.service.PaymentResponseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/payments/response")
@CrossOrigin("http://localhost:4200/")
@Tag(name = "Payment Responses", description = "API for storing and retrieving payment response details")
public class PaymentResponseController {

    @Autowired
    private PaymentResponseService paymentResponseService;

//    @PostMapping
//    public ResponseEntity<PaymentResponse> setPaymentDetails(@RequestBody PaymentResponse paymentResponse) {
//        PaymentResponse savedResponse = paymentResponseService.setPaymentDetails(paymentResponse);
//        return ResponseEntity.created(savedResponse);
//    }

    @PostMapping
    @Operation(summary = "Save payment response", description = "Stores payment response details returned from Razorpay or client callback")
    @ApiResponse(responseCode = "201", description = "Payment response saved successfully", content = @Content(schema = @Schema(implementation = PaymentResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid payment response data")
    public ResponseEntity<PaymentResponse> setPaymentDetails (@RequestBody PaymentResponse paymentResponse)
    {
        return  ResponseEntity.status(HttpStatus.CREATED).body(paymentResponseService.setPaymentDetails(paymentResponse));
    }

    @GetMapping
    @Operation(summary = "Get all payment responses", description = "Retrieves all saved payment responses")
    @ApiResponse(responseCode = "200", description = "List of payment responses retrieved successfully", content = @Content(schema = @Schema(implementation = PaymentResponse.class)))
    public ResponseEntity<List<PaymentResponse>> getAllPaymentDetails() {
        List<PaymentResponse> paymentResponses = paymentResponseService.getAllPaymentDetails();
        return ResponseEntity.status(HttpStatus.OK).body(paymentResponses);
    }


    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment response by order ID", description = "Retrieves payment response for a specific order ID")
    @ApiResponse(responseCode = "200", description = "Payment response found", content = @Content(schema = @Schema(implementation = PaymentResponse.class)))
    @ApiResponse(responseCode = "404", description = "Payment response not found for the given order ID")
    public ResponseEntity<PaymentResponse> getPaymentDetailsByOrderId(@PathVariable Long orderId) {
        PaymentResponse paymentResponse = paymentResponseService.getPaymentDetailsByOrderId(orderId);
        if(paymentResponse == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        else{
            return ResponseEntity.status(HttpStatus.OK).body(paymentResponse);
        }
    }


    @GetMapping("/payment/{paymentId}")
    @Operation(summary = "Get payment response by payment ID", description = "Retrieves payment response for a specific payment ID")
    @ApiResponse(responseCode = "200", description = "Payment response found", content = @Content(schema = @Schema(implementation = PaymentResponse.class)))
    @ApiResponse(responseCode = "404", description = "Payment response not found for the given payment ID")
    public ResponseEntity<PaymentResponse> getPaymentDetailsByPaymentId(@PathVariable("orderId") Long orderId) {
        System.out.println("Received request for payment ID: " + orderId);

        PaymentResponse paymentResponse = paymentResponseService.getPaymentDetailsByOrderId(orderId);

        if(paymentResponse == null)
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        else{
            return ResponseEntity.status(HttpStatus.OK).body(paymentResponse);
        }
    }


}
