package com.gestion.projectspringboot.service;

import com.gestion.projectspringboot.entity.User;
import com.gestion.projectspringboot.dto.UserDto;

import com.gestion.projectspringboot.repository.UserRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepo userRepo;

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public UserDto login(String email, String password) {
        Optional<User> user = userRepo.findByEmailAndPassword(email, password);
        return user.map(this::convertToDTO).orElse(null);
    }

    public UserDto signup(UserDto userDto) {
        if (userRepo.findByUsername(userDto.getUsername()).isPresent()) {
            return null; // Username already exists
        }
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(userDto.getPassword());
        user.setEmail(userDto.getEmail());
        user = userRepo.save(user);
        return convertToDTO(user);
    }

    public List<UserDto> getAllUsers() {
        return userRepo.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UserDto getUserById(Long id) {
        return userRepo.findById(id)
                .map(this::convertToDTO)
                .orElse(null);
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        Optional<User> optionalUser = userRepo.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setUsername(userDto.getUsername());
            user.setPassword(userDto.getPassword());
            user.setEmail(userDto.getEmail());
            user = userRepo.save(user);
            return convertToDTO(user);
        }
        return null;
    }

    public boolean deleteUser(Long id) {
        if (userRepo.existsById(id)) {
            userRepo.deleteById(id);
            return true;
        }
        return false;
    }

    private UserDto convertToDTO(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setPassword(user.getPassword());
        userDto.setEmail(user.getEmail());
        return userDto;
    }
}
