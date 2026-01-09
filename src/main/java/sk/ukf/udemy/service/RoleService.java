package sk.ukf.udemy.service;

import sk.ukf.udemy.entity.Role;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    Optional<Role> getRoleById(int id);

    List<Role> getAllRoles();

    Role saveRole(Role role);

    void deleteRole(int id);
}
