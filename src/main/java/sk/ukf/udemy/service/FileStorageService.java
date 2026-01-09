package sk.ukf.udemy.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {

    String storeProfileImage(MultipartFile file) throws IOException;

    String storePizzaImage(MultipartFile file) throws IOException;
}
