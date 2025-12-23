package com.example.acessdades.ra2.ac1.controler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.acessdades.ra2.ac1.model.User;
import com.example.acessdades.ra2.ac1.repository.UserRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

//Conroler
@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;


    //Crear usuario
    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {
            // Validar campos obligatorios
            if (user.getName() == null || user.getName().isEmpty() ||
                user.getDescription() == null || user.getDescription().isEmpty() ||
                user.getEmail() == null || user.getEmail().isEmpty() ||
                user.getPassword() == null || user.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Todos los campos obligatorios deben ser completados: name, description, email, password");
            }
            
            // Establecer fechas de creación y actualización
            Timestamp currentTime = Timestamp.valueOf(LocalDateTime.now());
            user.setDataCreated(currentTime);
            user.setDataUpdated(currentTime);
            
            // Insertar usuario en la base de datos
            int result = userRepository.insertUser(user);
            
            if (result > 0) {
                return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Usuario creado exitosamente con ID: " + user.getId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al crear el usuario");
            }
            
        } catch (Exception exception) {
            // Verificar si es error de email duplicado
            if (exception.getMessage().contains("Duplicate entry") && exception.getMessage().contains("email")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El email '" + user.getEmail() + "' ya está registrado");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al crear usuario: " + exception.getMessage());
        }
    }

    
    //Obtener los usuarios creados 
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userRepository.getAllUsers();
            
            // Según especificaciones: retorna null si no hay usuarios
            // También podríamos retornar lista vacía dependiendo de requerimientos
            if (users == null || users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(null);
            }
            
            return ResponseEntity.status(HttpStatus.OK).body(users);
            
        } catch (Exception exception) {
            // En caso de error, retornar null como especifica el requerimiento
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }
    }


    //Buscar usuario por nombre 
    @GetMapping("/users/{user_id}")
    public ResponseEntity<User> getUserById(@PathVariable("user_id") long user_id) {
        try {
            User user = userRepository.getUserById(user_id);
            
            if (user == null) {
                // Usuario no encontrado, retornar null como especifican los requerimientos
                return ResponseEntity.status(HttpStatus.OK).body(null);
            }
            
            return ResponseEntity.status(HttpStatus.OK).body(user);
            
        } catch (Exception exception) {
            // En caso de error, retornar null
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }
    }


    //Cambiar usuario nombre  
    @PutMapping("/users/{user_id}")
    public ResponseEntity<String> updateUser(
            @PathVariable("user_id") long user_id, 
            @RequestBody User userDetails) {
        try {
            // Verificar que el usuario existe
            User existingUser = userRepository.getUserById(user_id);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario con ID " + user_id + " no encontrado");
            }
            
            // Validar campos obligatorios
            if (userDetails.getName() == null || userDetails.getName().isEmpty() ||
                userDetails.getDescription() == null || userDetails.getDescription().isEmpty() ||
                userDetails.getEmail() == null || userDetails.getEmail().isEmpty() ||
                userDetails.getPassword() == null || userDetails.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Todos los campos obligatorios deben ser completados: name, description, email, password");
            }
            
            // Actualizar fecha de modificación
            userDetails.setDataUpdated(Timestamp.valueOf(LocalDateTime.now()));
            
            // Actualizar usuario en la base de datos
            int result = userRepository.updateUser(user_id, userDetails);
            
            if (result > 0) {
                return ResponseEntity.status(HttpStatus.OK)
                    .body("Usuario con ID " + user_id + " actualizado correctamente");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar el usuario");
            }
            
        } catch (Exception exception) {
            // Verificar si es error de email duplicado
            if (exception.getMessage().contains("Duplicate entry") && exception.getMessage().contains("email")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El email '" + userDetails.getEmail() + "' ya está registrado en otro usuario");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al actualizar usuario: " + exception.getMessage());
        }
    }

    //Cambiar el nombre de usuario 
    @PatchMapping("/users/{user_id}/name")
    public ResponseEntity<User> updateUserName(
            @PathVariable("user_id") long user_id, 
            @RequestParam("name") String name) {
        try {
            // Verificar que el usuario existe
            User existingUser = userRepository.getUserById(user_id);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.OK).body(null);
            }
            
            // Validar que el nombre no sea nulo o vacío
            if (name == null || name.isEmpty()) {
                // Retornar el usuario sin cambios si el nombre es inválido
                return ResponseEntity.status(HttpStatus.OK).body(existingUser);
            }
            
            // Actualizar solo el nombre y la fecha de modificación
            existingUser.setName(name);
            existingUser.setDataUpdated(Timestamp.valueOf(LocalDateTime.now()));
            
            // Actualizar en la base de datos
            int result = userRepository.updateUserName(user_id, name);
            
            if (result > 0) {
                // Obtener el usuario actualizado para retornarlo
                User updatedUser = userRepository.getUserById(user_id);
                return ResponseEntity.status(HttpStatus.OK).body(updatedUser);
            } else {
                return ResponseEntity.status(HttpStatus.OK).body(existingUser);
            }
            
        } catch (Exception exception) {
            // En caso de error, retornar null
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }
    }

    //Eliminar usuario 
    @DeleteMapping("/users/{user_id}")
    public ResponseEntity<String> deleteUser(@PathVariable("user_id") long user_id) {
        try {
            // Verificar que el usuario existe
            User existingUser = userRepository.getUserById(user_id);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario con ID " + user_id + " no encontrado");
            }
            
            int result = userRepository.deleteUser(user_id);
            
            if (result > 0) {
                return ResponseEntity.status(HttpStatus.OK)
                    .body("Usuario con ID " + user_id + " eliminado correctamente");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar el usuario");
            }
            
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al eliminar usuario: " + exception.getMessage());
        }
    }
}