package ru.vit4liy.backend.modules.identity.user;

import ru.vit4liy.base.bus.services.UserBusService;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserService extends EntityService<User> implements UserBusService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository, PermissionService permissionService) {
        super(userRepository, permissionService);
        this.userRepository = userRepository;
    }

    @Override
    public long create(Permissible executor, User entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "user.create");
        if (entity.getPlainPassword() != null && !entity.getPlainPassword().isBlank()) {
            entity.setPassword(entity.getPlainPassword());
            entity.setPlainPassword(null);
        }
        return super.create(executor, entity);
    }

    @Override
    public Optional<User> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "user.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, User entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "user.update");
        if (entity.getPlainPassword() != null && !entity.getPlainPassword().isBlank()) {
            entity.setPassword(entity.getPlainPassword());
            entity.setPlainPassword(null);
        } else if (entity.getPasswordHash() == null || entity.getPasswordHash().isBlank()) {
            User oldUser = userRepository.findById(entity.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            entity.setPasswordHash(oldUser.getPasswordHash());
        }
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "user.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<User> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "user.read");
        return super.getAll(executor);
    }

    public User register(Permissible permissible, String username, String password, String roleKey) throws Exception {
        permissionService.checkPermissions(permissible, "user.create");
        if (username == null || password == null) {
            throw new Exception("Username and password cannot be empty!");
        }
        if (findByUsername(permissible, username).isPresent()) {
            throw new Exception("User with username %s already exists!".formatted(username));
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        String role = (roleKey == null || roleKey.isEmpty() || !permissionService.isExists(roleKey))
                ? "default" : roleKey;
        user.setRole(role);
        return userRepository.findById(userRepository.create(user)).orElse(null);
    }

    public User registerAdmin(String password) throws Exception {
        String username = "admin";
        String roleKey = "admin";
        if (password == null) {
            throw new Exception("Password cannot be empty!");
        }
        if (findByUsernameInternal("admin").isPresent()) {
            throw new Exception("User with username %s already exists!".formatted("admin"));
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(roleKey);
        return userRepository.findById(userRepository.create(user)).orElse(null);
    }

    @Override
    public Optional<User> findByUsername(Permissible permissible, String username) throws Exception {
        permissionService.checkPermissions(permissible, "user.read");
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByUsernameInternal(String username) throws SQLException {
        return userRepository.findByUsername(username);
    }
}