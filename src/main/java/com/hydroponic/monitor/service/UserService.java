package com.hydroponic.monitor.service;
import com.hydroponic.monitor.dto.UserDto;
import com.hydroponic.monitor.model.User;
import com.hydroponic.monitor.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    public List<UserDto> getAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    public UserDto getById(Long id) {
        return toDto(findById(id));
    }
    public UserDto create(UserDto dto) {
        if (repository.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + dto.getUsername());
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole() != null ? dto.getRole() : "ROLE_USER");
        return toDto(repository.save(user));
    }
    public UserDto update(Long id, UserDto dto) {
        User user = findById(id);
        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRole() != null) user.setRole(dto.getRole());
        return toDto(repository.save(user));
    }
    public void delete(Long id) {
        repository.deleteById(id);
    }
    private User findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }
    private UserDto toDto(User u) {
        return UserDto.builder().id(u.getId()).username(u.getUsername()).role(u.getRole()).build();
    }
}

