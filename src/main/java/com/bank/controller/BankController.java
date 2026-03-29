package com.bank.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.bank.model.User;
import com.bank.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@RestController
public class BankController {

    @Autowired
    private UserRepository userRepository;

    // 🏠 HOME
    @GetMapping("/")
    public String home() {
        return "Online Banking System Running 🚀";
    }

    // ➕ CREATE USER
    @PostMapping("/addUser")
    public User addUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    // 📋 GET USERS
    @GetMapping("/getUsers")
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    // 💰 DEPOSIT
    @PutMapping("/deposit/{id}/{amount}")
    public User deposit(@PathVariable int id, @PathVariable double amount) {

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found ❌");
        }

        User user = optionalUser.get();
        user.setBalance(user.getBalance() + amount);

        return userRepository.save(user);
    }

    // 💸 WITHDRAW
    @PutMapping("/withdraw/{id}/{amount}")
    public User withdraw(@PathVariable int id, @PathVariable double amount) {

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found ❌");
        }

        User user = optionalUser.get();

        if (user.getBalance() < amount) {
            throw new RuntimeException("Insufficient Balance ❌");
        }

        user.setBalance(user.getBalance() - amount);

        return userRepository.save(user);
    }

    // 🔄 TRANSFER
    @PutMapping("/transfer/{fromId}/{toId}/{amount}")
    public String transfer(@PathVariable int fromId,
                           @PathVariable int toId,
                           @PathVariable double amount) {

        Optional<User> senderOpt = userRepository.findById(fromId);
        Optional<User> receiverOpt = userRepository.findById(toId);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return "User not found ❌";
        }

        User sender = senderOpt.get();
        User receiver = receiverOpt.get();

        if (sender.getBalance() < amount) {
            return "Insufficient balance ❌";
        }

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        userRepository.save(sender);
        userRepository.save(receiver);

        return "Transfer Successful ✅";
    }

    // ✏️ UPDATE USER (CORRECT POSITION)
    @PutMapping("/update/{id}")
    public User updateUser(@PathVariable int id, @RequestBody User newUser) {

        Optional<User> optionalUser = userRepository.findById(id);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found ❌");
        }

        User user = optionalUser.get();

        user.setName(newUser.getName());
        user.setEmail(newUser.getEmail());
        user.setPassword(newUser.getPassword());
        user.setBalance(newUser.getBalance());

        return userRepository.save(user);
    }
}