package ru.vit4liy.frontend.data.web.services;

import ru.vit4liy.base.bus.services.UserBusService;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.Permissible;

import java.util.List;
import java.util.Optional;

public class UserClientService implements UserBusService {
    @Override
    public long create(Permissible permissible, User user) throws Exception {
        return 0;
    }

    @Override
    public Optional<User> getById(Permissible permissible, long l) throws Exception {
        return Optional.empty();
    }

    @Override
    public boolean update(Permissible permissible, User user) throws Exception {
        return false;
    }

    @Override
    public boolean delete(Permissible permissible, long l) throws Exception {
        return false;
    }

    @Override
    public List<User> getAll(Permissible permissible) throws Exception {
        return List.of();
    }

    @Override
    public User register(Permissible permissible, String username, String password, String roleKey) throws Exception {
        return null;
    }

    @Override
    public Optional<User> findByUsername(Permissible permissible, String username) throws Exception {
        return Optional.empty();
    }
}
