package com.bcms.modules.user.service;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.modules.masterdata.repository.BusinessUnitRepository;
import com.bcms.modules.masterdata.repository.DepartmentRepository;
import com.bcms.modules.user.dto.UserCreateRequest;
import com.bcms.modules.user.dto.UserDto;
import com.bcms.modules.user.dto.UserUpdateRequest;
import com.bcms.modules.user.entity.Role;
import com.bcms.modules.user.entity.User;
import com.bcms.modules.user.entity.UserRole;
import com.bcms.modules.user.repository.RoleRepository;
import com.bcms.modules.user.repository.UserRepository;
import com.bcms.modules.user.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final DepartmentRepository departmentRepository;
    private final BusinessUnitRepository businessUnitRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<UserDto> search(String q, String status, Pageable pageable) {
        return userRepository.search(q, status, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public UserDto get(String id) {
        return toDto(userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id)));
    }

    @Transactional(readOnly = true)
    public UserDto getByEmail(String email) {
        return toDto(userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email)));
    }

    @Transactional
    public UserDto create(UserCreateRequest req) {
        if (userRepository.findByEmailIgnoreCase(req.email()).isPresent())
            throw new BusinessRuleException("Email already exists");

        User u = User.builder()
                .employeeCode(req.employeeCode())
                .fullName(req.fullName())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .departmentId(req.departmentId())
                .businessUnitId(req.businessUnitId())
                .status(req.status() == null ? "Active" : req.status())
                .managerUserId(req.managerUserId())
                .departmentHead(Boolean.TRUE.equals(req.departmentHead()))
                .jobTitle(req.jobTitle())
                .build();
        userRepository.save(u);
        assignRoles(u.getUserId(), req.roles());
        return toDto(u);
    }

    @Transactional
    public UserDto update(String id, UserUpdateRequest req) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        u.setFullName(req.fullName());
        u.setEmployeeCode(req.employeeCode());
        u.setDepartmentId(req.departmentId());
        u.setBusinessUnitId(req.businessUnitId());
        if (req.status() != null) u.setStatus(req.status());
        if (req.managerUserId() != null) u.setManagerUserId(req.managerUserId().isBlank() ? null : req.managerUserId());
        if (req.departmentHead() != null) u.setDepartmentHead(req.departmentHead());
        if (req.jobTitle() != null) u.setJobTitle(req.jobTitle());
        if (req.roles() != null) {
            userRoleRepository.deleteAll(userRoleRepository.findByUserId(id));
            assignRoles(id, req.roles());
        }
        return toDto(u);
    }

    @Transactional
    public void changePassword(String userId, String newPassword) {
        User u = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
        u.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public UserDto toggleStatus(String id, String status) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (status == null || status.isBlank()) throw new BusinessRuleException("Status is required");
        u.setStatus(status);
        return toDto(u);
    }

    private void assignRoles(String userId, List<String> roleNames) {
        for (String name : roleNames) {
            Role r = roleRepository.findByRoleNameIgnoreCase(name)
                    .orElseThrow(() -> new BusinessRuleException("Unknown role: " + name));
            userRoleRepository.save(UserRole.builder().userId(userId).roleId(r.getRoleId()).build());
        }
    }

    public UserDto toDto(User u) {
        Map<String, Object> dept = departmentRepository.findById(u.getDepartmentId())
                .map(d -> Map.<String, Object>of("id", d.getDepartmentId(), "name", d.getDepartmentName()))
                .orElse(Map.of("id", u.getDepartmentId(), "name", "Unknown"));
        Map<String, Object> bu = businessUnitRepository.findById(u.getBusinessUnitId())
                .map(b -> Map.<String, Object>of("id", b.getBusinessUnitId(), "name", b.getBusinessUnitName()))
                .orElse(Map.of("id", u.getBusinessUnitId(), "name", "Unknown"));
        List<String> roles = userRoleRepository.findActiveRolesByUserId(u.getUserId());
        String managerName = null;
        if (u.getManagerUserId() != null && !u.getManagerUserId().isBlank()) {
            managerName = userRepository.findById(u.getManagerUserId()).map(User::getFullName).orElse(null);
        }
        return new UserDto(u.getUserId(), u.getEmployeeCode(), u.getFullName(), u.getEmail(),
                (Long) dept.get("id"), (String) dept.get("name"), (Long) bu.get("id"), (String) bu.get("name"),
                u.getStatus(), roles,
                u.getManagerUserId(), managerName, u.isDepartmentHead(), u.getJobTitle());
    }

    @Transactional(readOnly = true)
    public List<UserDto> findByRole(String roleName) {
        List<String> ids = userRoleRepository.findUserIdsByRoleName(roleName);
        if (ids.isEmpty()) return List.of();
        return userRepository.findAllByIdIn(ids).stream().map(this::toDto).collect(Collectors.toList());
    }
}
