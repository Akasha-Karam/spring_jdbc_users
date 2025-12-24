package com.example.acessdades.ra2.ac1.controler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.acessdades.ra2.ac1.model.User;
import com.example.acessdades.ra2.ac1.service.UserService;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    // Crear usuario
    @PostMapping("/users")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {
            if (user.getName() == null || user.getName().isEmpty() ||
                user.getDescription() == null || user.getDescription().isEmpty() ||
                user.getEmail() == null || user.getEmail().isEmpty() ||
                user.getPassword() == null || user.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Todos los campos obligatorios deben ser completados: name, description, email, password");
            }

            Timestamp currentTime = Timestamp.valueOf(LocalDateTime.now());
            user.setDataCreated(currentTime);
            user.setDataUpdated(currentTime);

            int result = userService.createUser(user);

            if (result > 0) {
                return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Usuario creado exitosamente con ID: " + user.getId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al crear el usuario");
            }

        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("email")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El email '" + user.getEmail() + "' ya está registrado");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al crear usuario: " + e.getMessage());
        }
    }

    // Obtener todos los usuarios
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            if (users == null || users.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
            }
            return ResponseEntity.status(HttpStatus.OK).body(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Obtener usuario por ID
    @GetMapping("/users/{user_id}")
    public ResponseEntity<User> getUserById(@PathVariable("user_id") long user_id) {
        try {
            User user = userService.getUserById(user_id);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            return ResponseEntity.status(HttpStatus.OK).body(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Actualización completa (PUT)
    @PutMapping("/users/{user_id}")
    public ResponseEntity<String> updateUser(
            @PathVariable("user_id") long user_id,
            @RequestBody User userDetails) {
        try {
            User existingUser = userService.getUserById(user_id);

            if (userDetails.getName() == null || userDetails.getName().isEmpty() ||
                userDetails.getDescription() == null || userDetails.getDescription().isEmpty() ||
                userDetails.getEmail() == null || userDetails.getEmail().isEmpty() ||
                userDetails.getPassword() == null || userDetails.getPassword().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Todos los campos obligatorios deben ser completados: name, description, email, password");
            }

            if (existingUser != null) {
                userDetails.setDataUpdated(Timestamp.valueOf(LocalDateTime.now()));
                userService.updateUser(user_id, userDetails);
                return ResponseEntity.status(HttpStatus.OK)
                        .body("Usuario con ID " + user_id + " actualizado correctamente");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Usuario con ID " + user_id + " no encontrado");
            }

        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("email")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("El email '" + userDetails.getEmail() + "' ya está registrado en otro usuario");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al actualizar usuario: " + e.getMessage());
        }
    }

    // Actualización parcial: solo name
    @PatchMapping("/users/{user_id}/name")
    public ResponseEntity<User> updateUserName(
            @PathVariable("user_id") long user_id,
            @RequestParam("name") String name) {
        try {
            User existingUser = userService.getUserById(user_id);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            
            if (name != null && !name.isEmpty()) {
                existingUser.setName(name);
                existingUser.setDataUpdated(Timestamp.valueOf(LocalDateTime.now()));
                userService.updateUserName(user_id, name);
                return ResponseEntity.status(HttpStatus.OK).body(userService.getUserById(user_id));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Eliminar usuario
    @DeleteMapping("/users/{user_id}")
    public ResponseEntity<String> deleteUser(@PathVariable("user_id") long user_id) {
        try {
            User existingUser = userService.getUserById(user_id);
            if (existingUser != null) {
                userService.deleteUser(user_id);
                return ResponseEntity.status(HttpStatus.OK)
                        .body("Usuario con ID " + user_id + " eliminado correctamente");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Usuario con ID " + user_id + " no encontrado");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar usuario: " + e.getMessage());
        }
    }

    // Endpoint para subir imagen de usuario
    @PostMapping("/users/{user_id}/image")
    public ResponseEntity<String> uploadImage(
            @PathVariable("user_id") long user_id, 
            @RequestParam("imageFile") MultipartFile imageFile) {
        
        if (imageFile == null || imageFile.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El archivo de imagen no puede estar vacío");
        }
        
        // Verificar que sea una imagen JPG
        String contentType = imageFile.getContentType();
        String originalFilename = imageFile.getOriginalFilename();
        if (contentType == null || 
            (!contentType.equals("image/jpeg") && !contentType.equals("image/jpg")) ||
            (originalFilename != null && !originalFilename.toLowerCase().endsWith(".jpg") && 
             !originalFilename.toLowerCase().endsWith(".jpeg"))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Solo se permiten archivos de imagen JPG/JPEG");
        }
        
        try {
            String imageUrl = userService.saveUserImage(user_id, imageFile);
            return ResponseEntity.ok(imageUrl);
        } catch (Exception e) {
            if (e.getMessage().contains("Usuario no encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(e.getMessage());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al subir la imagen: " + e.getMessage());
        }
    }

    // Endpoint para carga masiva desde CSV
    @PostMapping("/users/upload-csv")
    public ResponseEntity<String> uploadCsv(@RequestParam("csvFile") MultipartFile csvFile) {
        if (csvFile == null || csvFile.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El archivo CSV no puede estar vacío");
        }
        
        // Verificar que sea un archivo CSV
        String originalFilename = csvFile.getOriginalFilename();
        if (originalFilename != null && !originalFilename.toLowerCase().endsWith(".csv")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Solo se permiten archivos CSV");
        }
        
        try {
            int totalRecords = userService.saveUserCsv(csvFile);
            return ResponseEntity.ok("Número total de registros añadidos a la base de datos: " + totalRecords);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo CSV: " + e.getMessage());
        }
    }

    // Endpoint para carga masiva desde JSON
    @PostMapping("/users/upload-json")
    public ResponseEntity<String> uploadJson(@RequestParam("jsonFile") MultipartFile jsonFile) {
        if (jsonFile == null || jsonFile.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El archivo JSON no puede estar vacío");
        }
        
        // Verificar que sea un archivo JSON
        String originalFilename = jsonFile.getOriginalFilename();
        if (originalFilename != null && !originalFilename.toLowerCase().endsWith(".json")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Solo se permiten archivos JSON");
        }
        
        try {
            int totalRecords = userService.saveUserJson(jsonFile);
            return ResponseEntity.ok("Número total de registros añadidos a la base de datos: " + totalRecords);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error en el formato del JSON: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo JSON: " + e.getMessage());
        }
    }
}