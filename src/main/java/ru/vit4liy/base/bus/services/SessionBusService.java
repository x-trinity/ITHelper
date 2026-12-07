package ru.vit4liy.base.bus.services;

import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.service.GenericEntityBusService;

import java.util.List;

public interface SessionBusService  extends GenericEntityBusService<Session> {
    List<Session> findByUsername(Permissible executor, String username);
}
