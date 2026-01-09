package sk.ukf.udemy.service;

import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;
import sk.ukf.udemy.dto.PasswordDto;
import sk.ukf.udemy.dto.UserRegisterDto;
import sk.ukf.udemy.entity.User;

import java.io.IOException;
import java.util.List;

public interface UserService {

    User findByEmail(String email);

    User findById(Long id);

    List<User> findAll();

    User save(User user);

    void delete(Long id);

    void register(@Valid UserRegisterDto dto);

    void changePassword(String email, PasswordDto dto);

    void changePasswordAsAdmin(User user, PasswordDto dto);

    String storeProfileImage(MultipartFile file) throws IOException;

}
