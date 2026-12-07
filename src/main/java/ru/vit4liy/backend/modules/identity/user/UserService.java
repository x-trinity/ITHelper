package ru.vit4liy.backend.modules.identity.user;

import ru.vit4liy.base.bus.services.UserBusService;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.util.Optional;

public class UserService extends EntityService<User> implements UserBusService {
    private UserRepository userRepository;

    public UserService(UserRepository entityRepository, PermissionService permissionService) {
        super(entityRepository, permissionService);
        this.userRepository = entityRepository;
    }

    public User register(Permissible permissible, String username, String password, String roleKey) throws Exception {
        if (username == null || password == null) {
            throw new Exception("Username and password cannot be empty!");
        }

        if (findByUsername(permissible, username).isPresent()) {
            throw new Exception("User with username %s already exists!".formatted(username));
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        String role = (roleKey == null || roleKey.isEmpty() ||
                !permissionService.isExists(roleKey))
                ? "default" : roleKey;
        user.setRole(role);

        return userRepository.findById(userRepository.create(user)).orElse(null);
    }

    @Override
    public Optional<User> findByUsername(Permissible permissible, String username) throws Exception{
        return userRepository.findByUsername(username);
    }
}
