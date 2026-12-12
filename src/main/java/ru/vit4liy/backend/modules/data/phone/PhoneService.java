package ru.vit4liy.backend.modules.data.phone;

import ru.vit4liy.base.bus.services.PhoneBusService;
import ru.vit4liy.base.model.phone.Phone;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PhoneService extends EntityService<Phone> implements PhoneBusService {
    private final PhoneRepository phoneRepository;

    public PhoneService(PhoneRepository phoneRepository, PermissionService permissionService) {
        super(phoneRepository, permissionService);
        this.phoneRepository = phoneRepository;
    }

    @Override
    public long create(Permissible executor, Phone entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<Phone> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, Phone entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<Phone> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.read");
        return super.getAll(executor);
    }

    public Optional<Phone> getPhoneByCorpNumber(Permissible executor, String corpNumber) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.read");
        return phoneRepository.findByCorpPhoneNumber(corpNumber);
    }

    public Optional<Phone> getPhoneByPublicNumber(Permissible executor, String publicNumber) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.read");
        return phoneRepository.findByPublicPhoneNumber(publicNumber);
    }

    public List<Phone> getPhonesByIp(Permissible executor, String ip) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "phone.read");
        return phoneRepository.findByIp(ip);
    }
}