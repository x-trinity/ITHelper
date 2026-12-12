package ru.vit4liy.backend.modules.data.type;

import ru.vit4liy.base.bus.services.TypeBusService;
import ru.vit4liy.base.model.type.Type;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TypeService extends EntityService<Type> implements TypeBusService {
    private final TypeRepository typeRepository;

    public TypeService(TypeRepository typeRepository, PermissionService permissionService) {
        super(typeRepository, permissionService);
        this.typeRepository = typeRepository;
    }

    @Override
    public long create(Permissible executor, Type entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<Type> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, Type entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<Type> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.read");
        return super.getAll(executor);
    }

    public Optional<Type> getTypeByDisplayName(Permissible executor, String displayName) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "type.read");
        return typeRepository.findByDisplayName(displayName);
    }
}
