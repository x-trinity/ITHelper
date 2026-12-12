package ru.vit4liy.backend.modules.data.typemark;

import ru.vit4liy.base.bus.services.TypeMarkBusService;
import ru.vit4liy.base.model.typemark.TypeMark;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TypeMarkService extends EntityService<TypeMark> implements TypeMarkBusService {
    private final TypeMarkRepository typeMarkRepository;

    public TypeMarkService(TypeMarkRepository typeMarkRepository, PermissionService permissionService) {
        super(typeMarkRepository, permissionService);
        this.typeMarkRepository = typeMarkRepository;
    }

    @Override
    public long create(Permissible executor, TypeMark entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<TypeMark> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, TypeMark entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<TypeMark> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.read");
        return super.getAll(executor);
    }

    public List<TypeMark> getTypeMarksByTypeId(Permissible executor, long typeId) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.read");
        return typeMarkRepository.findByTypeId(typeId);
    }

    public Optional<TypeMark> getTypeMarkByDisplayName(Permissible executor, String displayName) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "typemark.read");
        return typeMarkRepository.findByDisplayName(displayName);
    }
}
