package com.example.acessdades.ra2.ac1.controler;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.acessdades.ra2.ac1.model.User;
import com.example.acessdades.ra2.ac1.repository.UserRepository;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // Endpoint per crear usuaris
    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        user.setDataCreated(now);
        user.setDataUpdated(now);
        
        try {
            userRepository.insertUser(user);
            return ResponseEntity.ok("Usuari creat correctament");
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("No s'ha pogut crear l'usuari");
        }
    }

    // Endpoint per llegir tots els usuaris
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        if(users == null || users.isEmpty()){
            return ResponseEntity.ok(null);
        } else {
            return ResponseEntity.ok(users);
        }
    }

    // Endpoint per llegir un usuari segons la seva id
    @GetMapping("/users/{user_id}")
    public ResponseEntity<List<User>> getUser(@PathVariable Long user_id) {
        List<User> users = userRepository.findUserById(user_id);
        
        if(users == null || users.isEmpty()){
            return ResponseEntity.ok(null);
        } else {
            return ResponseEntity.ok(users);
        }
    }

    // Endpoint per actualitzar un usuari de forma completa segons la seva id
    @PutMapping("/users/{user_id}")
    public ResponseEntity<String> updateUser(@PathVariable Long user_id, 
                                            @RequestBody User user) {
        try {
            int rowsUpdated = userRepository.update(user_id, user);
            
            if (rowsUpdated == 0) {
                return ResponseEntity.ok("Usuari amb id " + user_id + " no trobat");
            }
            
            return ResponseEntity.ok("Informació de l'usuari actualitzada correctament");
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("No s'ha pogut actualitzar l'usuari");
        }
    }

    // Endpoint per actualitzar el nom d'un usuari segons la seva id
    @PatchMapping("/users/{user_id}/name")
    public ResponseEntity<List<User>> updateUserName(@PathVariable long user_id,
                                                    @RequestParam String name) {
        int rows = userRepository.updateUserName(user_id, name);
        
        if(rows == 0){
            return ResponseEntity.ok(null);
        }
        
        List<User> updatedUser = userRepository.findUserById(user_id);
        return ResponseEntity.ok(updatedUser);
    }

    // Endpoint per esborrar un usuari segons la seva id
    @DeleteMapping("/users/{user_id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long user_id) {
        int rows = userRepository.delete(user_id);
        
        if (rows == 0){
            return ResponseEntity.ok("Usuari amb id " + user_id + " no trobat");
        }
        
        return ResponseEntity.ok("Usuari eliminat correctament");
    }
}