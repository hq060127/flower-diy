package com.example.bouquet.service;

import com.example.bouquet.entity.User;
import com.example.bouquet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User register(String username, String password, String confirmPassword,
                         String realName, String phone, String address) {
        if (username == null || username.trim().length() < 3 || username.trim().length() > 20) {
            throw new IllegalArgumentException("用户名长度需在 3 ~ 20 个字符之间");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码不能少于 6 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        String name = username.trim();
        if (userRepository.existsByUsername(name)) {
            throw new IllegalArgumentException("该用户名已被注册，请更换一个");
        }
        if (phone != null && !phone.isBlank() && !phone.trim().matches("1\\d{10}")) {
            throw new IllegalArgumentException("请输入 11 位手机号");
        }
        User user = new User();
        user.setUsername(name);
        user.setPassword(encode(name, password));
        user.setRealName(realName == null || realName.isBlank() ? name : realName.trim());
        user.setPhone(phone == null ? null : phone.trim());
        user.setAddress(address == null ? null : address.trim());
        user.setRole(User.ROLE_CUSTOMER);
        return userRepository.save(user);
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("请输入用户名和密码");
        }
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (!encode(user.getUsername(), password).equals(user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User getRequired(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    public String encode(String username, String rawPassword) {
        return sha256(username + "::" + rawPassword);
    }

    private String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("无法计算密码摘要", e);
        }
    }
}
