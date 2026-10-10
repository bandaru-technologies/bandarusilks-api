package com.bandarusilks.api.auth.service;

import com.bandarusilks.api.common.exception.ApiException;
import com.bandarusilks.api.auth.model.User;
import com.bandarusilks.api.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/** Resolves the {@link User} entity behind the current request's JWT subject. */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User resolve(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Unknown user"));
    }
}
