package com.bandarusilks.api.orders.repository;

import com.bandarusilks.api.orders.model.Address;
import com.bandarusilks.api.auth.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUser(User user);

    Optional<Address> findByIdAndUser(Long id, User user);
}
