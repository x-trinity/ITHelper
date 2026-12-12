package ru.vit4liy.backend.modules.data.intersections.locationPhone;

import ru.vit4liy.base.bus.services.LocationPhoneBusService;
import ru.vit4liy.base.model.intersections.LocationPhone;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.misc.MultiId;
import ru.vit4liy.rsc.repository.IntersectionRepository;
import ru.vit4liy.rsc.service.IntersectionService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class LocationPhoneService extends IntersectionService<LocationPhone> implements LocationPhoneBusService {
    public LocationPhoneService(IntersectionRepository<LocationPhone> intersectionRepository, PermissionService permissionService) {
        super(intersectionRepository, permissionService);
    }

    @Override
    public MultiId<Long> create(Permissible executor, LocationPhone entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<LocationPhone> getById(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.read");
        return super.getById(executor, id);
    }

    @Override
    public List<LocationPhone> findAllByIdA(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.read");
        return super.findAllByIdA(executor, id);
    }

    @Override
    public List<LocationPhone> findAllByIdB(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.read");
        return super.findAllByIdB(executor, id);
    }

    @Override
    public boolean update(Permissible executor, LocationPhone entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<LocationPhone> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "location_phone.read");
        return super.getAll(executor);
    }
}
