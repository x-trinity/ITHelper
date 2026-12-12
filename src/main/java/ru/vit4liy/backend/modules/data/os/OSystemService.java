package ru.vit4liy.backend.modules.data.os;

import ru.vit4liy.base.bus.services.OSystemBusService;
import ru.vit4liy.base.model.device.system.OSystem;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OSystemService extends EntityService<OSystem> implements OSystemBusService {
    private final OSystemRepository oSystemRepository;

    public OSystemService(OSystemRepository oSystemRepository, PermissionService permissionService) {
        super(oSystemRepository, permissionService);
        this.oSystemRepository = oSystemRepository;
    }

    @Override
    public long create(Permissible executor, OSystem entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "os.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<OSystem> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "os.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, OSystem entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "os.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "os.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<OSystem> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "os.read");
        return super.getAll(executor);
    }
}