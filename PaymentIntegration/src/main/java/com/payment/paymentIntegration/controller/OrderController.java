package com.payment.paymentIntegration.controller;


import com.payment.paymentIntegration.dto.StatusRequestDto;
import com.payment.paymentIntegration.entity.Orders;
import com.payment.paymentIntegration.entity.Status;
import com.payment.paymentIntegration.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
@CrossOrigin("http://localhost:4200/")
@Tag(name = "Orders", description = "API for managing orders")
public class OrderController {

    @Autowired
    private OrderService ordersService;

    // to create a new order
    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates and stores a new order in the database")
    @ApiResponse(responseCode = "200", description = "Order created successfully", content = @Content(schema = @Schema(implementation = Orders.class)))
    @ApiResponse(responseCode = "400", description = "Invalid order data")
    public ResponseEntity<Orders> createOrder(@org.springframework.web.bind.annotation.RequestBody Orders order) {
        Orders createdOrder = ordersService.createOrder(order);
        return ResponseEntity.ok(createdOrder);
    }

    // To get all list of the orders
    @GetMapping
    @Operation(summary = "Get all orders", description = "Retrieves a list of all orders in the database")
    @ApiResponse(responseCode = "200", description = "List of orders retrieved successfully", content = @Content(schema = @Schema(implementation = Orders.class)))
    public ResponseEntity<List<Orders>> getAllOrders() {
        List<Orders> ordersList = ordersService.getAllOrders();
        return ResponseEntity.ok(ordersList);
    }

    // TO fetch order from given id
    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Retrieves a specific order by its ID")
    @ApiResponse(responseCode = "200", description = "Order found", content = @Content(schema = @Schema(implementation = Orders.class)))
    @ApiResponse(responseCode = "404", description = "Order not found")
    public ResponseEntity<Orders> getOrderById(@PathVariable Long id) {
        Orders order = ordersService.getOrderById(id);
        if(order == null)
        {
            return ResponseEntity.notFound().build();
        }
        else{
            return ResponseEntity.ok(order);
        }
    }


    // This code is use to change status
    @PutMapping("/status")
    @Operation(summary = "Update order status", description = "Updates the status of an existing order")
    @ApiResponse(responseCode = "200", description = "Order status updated successfully", content = @Content(schema = @Schema(implementation = Orders.class)))
    @ApiResponse(responseCode = "404", description = "Order not found")
    public ResponseEntity<Orders> updateOrderStatus(@org.springframework.web.bind.annotation.RequestBody StatusRequestDto statusRequestDto) {
        Orders updatedOrder = ordersService.updateOrderStatus(statusRequestDto.getOrderId(),statusRequestDto.getStatus());

        if (updatedOrder != null)
        {
            return ResponseEntity.ok(updatedOrder);
        }
        else
        {
            return ResponseEntity.notFound().build();
        }
    }
}




