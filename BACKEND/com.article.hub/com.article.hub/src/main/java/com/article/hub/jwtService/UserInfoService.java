package com.article.hub.jwtService;

import com.article.hub.dao.UserInfoRepository;
import com.article.hub.entity.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserInfoService implements UserDetailsService {

    private final UserInfoRepository repository;

    @Autowired
    public UserInfoService(UserInfoRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Convert email to lowercase for consistent lookup
        String normalizedEmail = email.toLowerCase();

        Optional<UserInfo> userDetails = repository.findByEmail(normalizedEmail);

        if (userDetails.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + normalizedEmail);
        }

        UserInfo userInfo = userDetails.get();

        // Validate required fields before creating UserDetails
        if (userInfo.getEmail() == null || userInfo.getPassword() == null || userInfo.getStatus() == null) {
            throw new UsernameNotFoundException("User data incomplete for email: " + normalizedEmail);
        }

        return new UserInfoDetails(userInfo);
    }
}