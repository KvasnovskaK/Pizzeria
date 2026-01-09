package sk.ukf.udemy.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import sk.ukf.udemy.dao.RoleRepository;
import sk.ukf.udemy.dao.UserRepository;
import sk.ukf.udemy.dto.PasswordDto;
import sk.ukf.udemy.dto.UserRegisterDto;
import sk.ukf.udemy.entity.Role;
import sk.ukf.udemy.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    /* ===== FIND ===== */

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /* ===== SAVE (CREATE / UPDATE) ===== */

    @Override
    @Transactional
    public User save(User incoming) {

        /* ===== NOVÝ POUŽÍVATEĽ ===== */
        if (incoming.getId() == null) {

            if (userRepository.existsByEmail(incoming.getEmail())) {
                throw new IllegalArgumentException(
                        "Používateľ s týmto emailom už existuje."
                );
            }

            // default rola – rovnaká logika ako Udemy
            Role defaultRole = new Role();
            defaultRole.setId(1L); // CUSTOMER
            incoming.setRoles(Set.of(defaultRole));

            incoming.setPassword(
                    passwordEncoder.encode(incoming.getPassword())
            );

            return userRepository.save(incoming);
        }

        /* ===== EXISTUJÚCI POUŽÍVATEĽ ===== */
        User existing = userRepository.findById(incoming.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        /* EMAIL – KRITICKÁ OPRAVA */
        if (incoming.getEmail() != null && !incoming.getEmail().isBlank()) {
            if (userRepository.existsByEmailAndIdNot(incoming.getEmail(), incoming.getId())) {
                throw new IllegalArgumentException("Tento email je už používaný.");
            }
            existing.setEmail(incoming.getEmail());
        }



        /* OSTATNÉ POLIA */
        existing.setFirstName(incoming.getFirstName());
        existing.setLastName(incoming.getLastName());
        existing.setAddress(incoming.getAddress());
        existing.setPhone(incoming.getPhone());

        return existing; // dirty checking
    }

        /* ===== DELETE ===== */

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public void register(UserRegisterDto dto) {

        // 1. zhoda hesiel
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Heslá sa nezhodujú");
        }

        // 2. kontrola emailu
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Používateľ s týmto emailom už existuje");
        }

        // 3. mapovanie DTO → entita
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());

        // 4. hashovanie hesla
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // 5. priradenie roly CUSTOMER
        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException("Rola CUSTOMER neexistuje")
                );

        user.setRoles(Set.of(customerRole));

        // 6. uloženie
        userRepository.save(user);
    }

    @Override
    public void changePassword(String email, PasswordDto dto) {

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Heslá sa nezhodujú");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Používateľ neexistuje"));

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Aktuálne heslo nie je správne");
        }

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
    }


    @Override
    public void changePasswordAsAdmin(User user, PasswordDto dto) {

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Heslá sa nezhodujú");
        }

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
    }

    @Override
    public String storeProfileImage(MultipartFile file) throws IOException {

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

        String filename = UUID.randomUUID() + extension;

        Path uploadPath = Paths.get(uploadDir, "profiles");
        Files.createDirectories(uploadPath);

        Path filePath = uploadPath.resolve(filename);
        Files.write(filePath, file.getBytes());

        return filename;
    }



}
