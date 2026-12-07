package ru.vit4liy.frontend.data.web.services;

import ru.vit4liy.base.bus.services.SessionBusService;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.perm.Permissible;

import java.util.List;
import java.util.Optional;

public class SessionClientService implements SessionBusService {
    @Override
    public long create(Permissible permissible, Session session) throws Exception {
        return 0;
    }

    @Override
    public Optional<Session> getById(Permissible permissible, long l) throws Exception {
        return Optional.empty();
    }

    @Override
    public boolean update(Permissible permissible, Session session) throws Exception {
        return false;
    }

    @Override
    public boolean delete(Permissible permissible, long l) throws Exception {
        return false;
    }

    @Override
    public List<Session> getAll(Permissible permissible) throws Exception {
        return List.of();
    }
}
