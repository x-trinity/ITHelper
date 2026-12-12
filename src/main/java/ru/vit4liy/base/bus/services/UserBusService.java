package ru.vit4liy.base.bus.services;

import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.service.GenericEntityBusService;
import java.util.Optional;

public interface UserBusService extends GenericEntityBusService<User> {
    User register(Permissible permissible, String username, String password, String roleKey) throws Exception;
    User registerAdmin(String password) throws Exception;
    Optional<User> findByUsername(Permissible permissible, String username) throws Exception;
}