package com.griddynamics.reactive.course.userordersservice.controller;

import com.griddynamics.reactive.course.userordersservice.domain.UserOrderDTO;
import com.griddynamics.reactive.course.userordersservice.service.UserOrderSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
@RequiredArgsConstructor
@RequestMapping("/userOrdersService")
public class UserOrdersController {

    private final UserOrderSearchService userOrderSearchService;

    @Validated
    @GetMapping("/users/orders")
    public Flux<UserOrderDTO> getUsersOrders(@RequestParam String userId) {
        return userOrderSearchService.getUserOrder(userId);
    }

}
