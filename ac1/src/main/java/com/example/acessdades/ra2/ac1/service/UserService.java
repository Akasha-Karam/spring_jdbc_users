package com.example.acessdades.ra2.ac1.service;

import com.example.acessdades.ra2.ac1.model.User;
import com.example.acessdades.ra2.ac1.repository.UserRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper mapper = new ObjectMapper();

    // Métodos CRUD básicos
    public int createUser(User user) {
        return userRepository.insertUser(user);
    }

    public java.util.List<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    public User getUserById(long userId) {
        return userRepository.getUserById(userId);
    }

    public int updateUser(long userId, User user) {
        return userRepository.updateUser(userId, user);
    }

    public int updateUserName(long userId, String name) {
        return userRepository.updateUserName(userId, name);
    }

    public int deleteUser(long userId) {
        return userRepository.deleteUser(userId);
    }

    public String saveUserImage(long userId, MultipartFile imageFile) throws Exception {
        // Verificar si el usuario existe
        User user = userRepository.getUserById(userId);
        if (user == null) {
            throw new Exception("Usuario con id " + userId + " no encontrado");
        }

        // Crear carpeta si no existe
        Path imagesFolder = Paths.get("src/main/resources/public/images");
        Files.createDirectories(imagesFolder);

        // Generar nombre de archivo
        String originalFileName = imageFile.getOriginalFilename();
        if (originalFileName == null || !originalFileName.toLowerCase().endsWith(".jpg")) {
            throw new Exception("El archivo debe ser una imagen JPG");
        }
        
        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = "User_" + userId + extension;

        // Guardar imagen
        Path filePath = imagesFolder.resolve(newFileName);
        try (InputStream inputStream = imageFile.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }

        // Actualizar base de datos
        String imagePath = "/images/" + newFileName;
        int result = userRepository.updateImagePath(userId, imagePath);
        
        if (result <= 0) {
            throw new Exception("Error al guardar la ruta de la imagen en la base de datos");
        }

        return imagePath;
    }

    public int saveUserCsv(MultipartFile csvFile) {
        int counter = 0;
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // Crear directorio "csv_processed" si no existe
        File carpeta = new File("src/main/resources/public/csv_processed");
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // Archivo destino en la carpeta
        File archivoDestino = new File(carpeta, csvFile.getOriginalFilename());

        // Guardar el CSV subido en el directorio
        try {
            Files.copy(csvFile.getInputStream(),
                    archivoDestino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }

        // Leer CSV línea por línea
        try (BufferedReader br = new BufferedReader(new InputStreamReader(csvFile.getInputStream()))) {
            String linea;
            int numeroLinea = 0;

            while ((linea = br.readLine()) != null) {
                numeroLinea++;

                if (numeroLinea == 1) continue; // Saltar cabecera
                if (linea.trim().isEmpty()) continue;

                String[] campos = linea.split(",");
                if (campos.length < 4) continue;

                // Guardar en la base de datos
                User user = new User();
                user.setName(campos[0].trim());
                user.setDescription(campos[1].trim());
                user.setEmail(campos[2].trim());
                user.setPassword(campos[3].trim());
                user.setDataCreated(now);
                user.setDataUpdated(now);

                int result = userRepository.insertUser(user);
                if (result > 0) {
                    counter++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }

        return counter;
    }

    public int saveUserJson(MultipartFile jsonFile) {
        int counter = 0;
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // Crear directorio "json_processed" si no existe
        File carpeta = new File("src/main/resources/public/json_processed");
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // Archivo destino en la carpeta
        File archivoDestino = new File(carpeta, jsonFile.getOriginalFilename());

        // Guardar el JSON subido en el directorio
        try {
            Files.copy(jsonFile.getInputStream(),
                    archivoDestino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }

        // Leer JSON y procesar usuarios
        try {
            JsonNode root = mapper.readTree(jsonFile.getInputStream());

            // Acceder al nodo de datos
            JsonNode dataNode = root.path("data");
            
            // Validar control
            JsonNode controlNode = dataNode.path("control");
            if (!controlNode.asText().equals("OK")) {
                return -2;
            }

            // Validar count
            int expectedCount = dataNode.path("count").asInt();
            JsonNode usersNode = dataNode.path("users");
            if (usersNode.size() != expectedCount) {
                return -3;
            }

            // Recorrer usuarios
            for (JsonNode userNode : usersNode) {
                User user = new User();
                user.setName(userNode.path("name").asText());
                user.setDescription(userNode.path("description").asText());
                user.setEmail(userNode.path("email").asText());
                user.setPassword(userNode.path("password").asText());
                user.setDataCreated(now);
                user.setDataUpdated(now);

                int result = userRepository.insertUser(user);
                if (result > 0) {
                    counter++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return -4;
        }

        return counter;
    }
}