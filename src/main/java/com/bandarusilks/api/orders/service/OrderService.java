package com.bandarusilks.api.orders.service;

import com.bandarusilks.api.orders.dto.AddressDto;
import com.bandarusilks.api.orders.dto.AdminOrderDto;
import com.bandarusilks.api.orders.dto.CreateOrderRequest;
import com.bandarusilks.api.orders.dto.CreateOrderResponse;
import com.bandarusilks.api.orders.dto.OrderDto;
import com.bandarusilks.api.orders.dto.OrderItemDto;
import com.bandarusilks.api.orders.dto.VerifyPaymentRequest;
import com.bandarusilks.api.common.exception.ApiException;
import com.bandarusilks.api.orders.model.Address;
import com.bandarusilks.api.cart.model.CartItem;
import com.bandarusilks.api.orders.model.Order;
import com.bandarusilks.api.orders.model.OrderItem;
import com.bandarusilks.api.orders.model.OrderStatus;
import com.bandarusilks.api.auth.model.User;
import com.bandarusilks.api.orders.repository.AddressRepository;
import com.bandarusilks.api.cart.repository.CartItemRepository;
import com.bandarusilks.api.orders.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final RazorpayService razorpayService;

    /**
     * Snapshots the user's current cart into a pending Order (status CREATED)
     * and opens a matching Razorpay order so the frontend can launch the
     * Checkout.js widget.
     */
    @Transactional
    public CreateOrderResponse createOrder(User user, CreateOrderRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your cart is empty");
        }

        Address shipTo = resolveAddress(user, request);

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber("BS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setStatus(OrderStatus.CREATED);
        order.setShipFullName(shipTo.getFullName());
        order.setShipPhone(shipTo.getPhone());
        order.setShipLine1(shipTo.getLine1());
        order.setShipLine2(shipTo.getLine2());
        order.setShipCity(shipTo.getCity());
        order.setShipState(shipTo.getState());
        order.setShipPincode(shipTo.getPincode());
        order.setShipCountry(shipTo.getCountry());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            if (ci.getQuantity() > ci.getProduct().getStockQuantity()) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Only " + ci.getProduct().getStockQuantity() + " left in stock for "
                                + ci.getProduct().getName());
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(ci.getProduct());
            item.setProductName(ci.getProduct().getName());
            item.setUnitPrice(ci.getProduct().getPrice());
            item.setQuantity(ci.getQuantity());
            order.getItems().add(item);
            total = total.add(ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }
        order.setTotalAmount(total);

        long amountInPaise = total.multiply(BigDecimal.valueOf(100)).longValueExact();
        String razorpayOrderId = razorpayService.createOrder(amountInPaise, order.getOrderNumber());
        order.setRazorpayOrderId(razorpayOrderId);

        orderRepository.save(order);

        return new CreateOrderResponse(order.getId(), order.getOrderNumber(), razorpayOrderId, amountInPaise,
                "INR", razorpayService.getKeyId());
    }

    @Transactional
    public OrderDto verifyPayment(User user, VerifyPaymentRequest request) {
        Order order = orderRepository.findByIdAndUser(request.orderId(), user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));

        boolean valid = razorpayService.verifySignature(
                request.razorpayOrderId(), request.razorpayPaymentId(), request.razorpaySignature());
        if (!valid) {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            orderRepository.save(order);
            throw new ApiException(HttpStatus.BAD_REQUEST, "Payment signature verification failed");
        }

        order.setStatus(OrderStatus.PAID);
        order.setRazorpayPaymentId(request.razorpayPaymentId());
        order.setRazorpaySignature(request.razorpaySignature());
        orderRepository.save(order);

        // Decrement stock now that payment is confirmed, then clear the cart.
        for (OrderItem item : order.getItems()) {
            var product = item.getProduct();
            if (product != null) {
                product.setStockQuantity(Math.max(0, product.getStockQuantity() - item.getQuantity()));
            }
        }
        cartItemRepository.deleteByUser(user);

        return toDto(order);
    }

    public List<OrderDto> findAll(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::toDto).toList();
    }

    /** Orders customers have actually placed (excludes unpaid carts-in-checkout), newest first. */
    @Transactional(readOnly = true)
    public List<AdminOrderDto> findAllForAdmin() {
        return orderRepository.findByStatusNotOrderByCreatedAtDesc(OrderStatus.CREATED).stream()
                .map(o -> new AdminOrderDto(o.getId(), o.getOrderNumber(), o.getStatus(), o.getTotalAmount(),
                        o.getItems().stream()
                                .map(i -> new OrderItemDto(i.getProduct() != null ? i.getProduct().getId() : null,
                                        i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                                .toList(),
                        o.getUser().getUsername(), o.getShipFullName(), o.getShipPhone(), o.getShipLine1(),
                        o.getShipLine2(), o.getShipCity(), o.getShipState(), o.getShipPincode(),
                        o.getRazorpayPaymentId(), o.getCreatedAt()))
                .toList();
    }

    public OrderDto findOne(User user, Long id) {
        Order order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        return toDto(order);
    }

    private Address resolveAddress(User user, CreateOrderRequest request) {
        if (request.addressId() != null) {
            return addressRepository.findByIdAndUser(request.addressId(), user)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found"));
        }
        if (request.newAddress() != null) {
            AddressDto dto = request.newAddress();
            Address address = new Address();
            address.setUser(user);
            address.setFullName(dto.fullName());
            address.setPhone(dto.phone());
            address.setLine1(dto.line1());
            address.setLine2(dto.line2());
            address.setCity(dto.city());
            address.setState(dto.state());
            address.setPincode(dto.pincode());
            address.setCountry(dto.country() == null || dto.country().isBlank() ? "India" : dto.country());
            return addressRepository.save(address);
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "A shipping address is required");
    }

    private OrderDto toDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(i -> new OrderItemDto(i.getProduct() != null ? i.getProduct().getId() : null,
                        i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                .toList();
        return new OrderDto(order.getId(), order.getOrderNumber(), order.getStatus(), order.getTotalAmount(), items,
                order.getShipFullName(), order.getShipLine1(), order.getShipLine2(), order.getShipCity(),
                order.getShipState(), order.getShipPincode(), order.getCreatedAt());
    }
}
