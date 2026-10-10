package com.bandarusilks.api.orders.service;

import com.bandarusilks.api.orders.dto.AddressDto;
import com.bandarusilks.api.orders.model.Address;
import com.bandarusilks.api.auth.model.User;
import com.bandarusilks.api.orders.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    public java.util.List<AddressDto> findAll(User user) {
        return addressRepository.findByUser(user).stream().map(this::toDto).toList();
    }

    public AddressDto create(User user, AddressDto dto) {
        Address address = new Address();
        address.setUser(user);
        apply(address, dto);
        addressRepository.save(address);
        return toDto(address);
    }

    /** Saves and returns the managed entity (used internally by order placement). */
    Address createEntity(User user, AddressDto dto) {
        Address address = new Address();
        address.setUser(user);
        apply(address, dto);
        return addressRepository.save(address);
    }

    private void apply(Address address, AddressDto dto) {
        address.setFullName(dto.fullName());
        address.setPhone(dto.phone());
        address.setLine1(dto.line1());
        address.setLine2(dto.line2());
        address.setCity(dto.city());
        address.setState(dto.state());
        address.setPincode(dto.pincode());
        address.setCountry(dto.country() == null || dto.country().isBlank() ? "India" : dto.country());
    }

    private AddressDto toDto(Address a) {
        return new AddressDto(a.getId(), a.getFullName(), a.getPhone(), a.getLine1(), a.getLine2(), a.getCity(),
                a.getState(), a.getPincode(), a.getCountry());
    }
}
