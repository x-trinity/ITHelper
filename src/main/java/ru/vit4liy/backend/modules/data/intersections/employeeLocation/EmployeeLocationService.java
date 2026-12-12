package ru.vit4liy.backend.modules.data.intersections.employeeLocation;

import ru.vit4liy.base.bus.services.EmployeeLocationBusService;
import ru.vit4liy.base.model.intersections.EmployeeLocation;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.misc.MultiId;
import ru.vit4liy.rsc.repository.IntersectionRepository;
import ru.vit4liy.rsc.service.IntersectionService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EmployeeLocationService extends IntersectionService<EmployeeLocation> implements EmployeeLocationBusService {
    public EmployeeLocationService(IntersectionRepository<EmployeeLocation> intersectionRepository, PermissionService permissionService) {
        super(intersectionRepository, permissionService);
    }

    @Override
    public MultiId<Long> create(Permissible executor, EmployeeLocation entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<EmployeeLocation> getById(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.read");
        return super.getById(executor, id);
    }

    @Override
    public List<EmployeeLocation> findAllByIdA(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.read");
        return super.findAllByIdA(executor, id);
    }

    @Override
    public List<EmployeeLocation> findAllByIdB(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.read");
        return super.findAllByIdB(executor, id);
    }

    @Override
    public boolean update(Permissible executor, EmployeeLocation entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, MultiId<Long> id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<EmployeeLocation> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "employee_location.read");
        return super.getAll(executor);
    }
}
