package ru.vit4liy.backend.modules.data.intersections.deviceLocation;

import ru.vit4liy.base.bus.services.DeviceLocationBusService;
import ru.vit4liy.base.model.intersections.DeviceLocation;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.misc.MultiId;
import ru.vit4liy.rsc.repository.IntersectionRepository;
import ru.vit4liy.rsc.service.IntersectionService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DeviceLocationService extends IntersectionService<DeviceLocation> implements DeviceLocationBusService {
    public DeviceLocationService(IntersectionRepository<DeviceLocation> intersectionRepository, PermissionService permissionService) {
        super(intersectionRepository, permissionService);
    }

    @Override
    public MultiId<Long> create(Permissible executor, DeviceLocation entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<DeviceLocation> getById(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.read");
        return super.getById(executor, id);
    }

    @Override
    public List<DeviceLocation> findAllByIdA(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.read");
        return super.findAllByIdA(executor, id);
    }

    @Override
    public List<DeviceLocation> findAllByIdB(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.read");
        return super.findAllByIdB(executor, id);
    }

    @Override
    public boolean update(Permissible executor, DeviceLocation entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<DeviceLocation> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device_location.read");
        return super.getAll(executor);
    }
}
