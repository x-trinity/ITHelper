package ru.vit4liy.base.bus.services;

import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.service.GenericEntityBusService;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SessionBusService extends GenericEntityBusService<Session> {
    List<Session> findByUsername(Permissible executor, String username) throws Exception;
    Optional<Session> findByRefreshToken(String refreshToken) throws SQLException;
    Optional<Session> findByUsernameAndDevice(String username, String device) throws SQLException;
    void revokeByUsernameAndDevice(String username, String device) throws SQLException;
    void updateSession(Session session) throws SQLException;
}