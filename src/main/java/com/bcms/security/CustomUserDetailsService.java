package com.bcms.security;

import com.bcms.modules.user.entity.User;
import com.bcms.modules.user.entity.UserRole;
import com.bcms.modules.user.repository.UserRepository;
import com.bcms.modules.user.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User u = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        List<String> roles = userRoleRepository.findActiveRolesByUserId(u.getUserId());
        return new UserPrincipal(u.getUserId(), u.getEmail(), u.getFullName(),
                u.getPasswordHash(), u.getDepartmentId(), u.getBusinessUnitId(), u.getStatus(), roles);
    }

    @Transactional(readOnly = true)
    public UserPrincipal loadById(String userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userId));
        List<String> roles = userRoleRepository.findActiveRolesByUserId(u.getUserId());
        return new UserPrincipal(u.getUserId(), u.getEmail(), u.getFullName(),
                u.getPasswordHash(), u.getDepartmentId(), u.getBusinessUnitId(), u.getStatus(), roles);
    }
}
