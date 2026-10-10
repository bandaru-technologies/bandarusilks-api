package com.bandarusilks.api.orders.controller;

import com.bandarusilks.api.orders.dto.AddressDto;
import com.bandarusilks.api.orders.service.AddressService;
import com.bandarusilks.api.auth.service.CurrentUserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<AddressDto> findAll(Authentication authentication) {
        return addressService.findAll(currentUserService.resolve(authentication));
    }

    @PostMapping
    public AddressDto create(Authentication authentication, @RequestBody AddressDto request) {
        return addressService.create(currentUserService.resolve(authentication), request);
    }
}
