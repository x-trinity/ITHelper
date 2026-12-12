package ru.vit4liy.backend.modules.data.device;

import ru.vit4liy.base.bus.services.DeviceBusService;
import ru.vit4liy.base.model.device.Device;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.service.EntityService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DeviceService extends EntityService<Device> implements DeviceBusService {
    private final DeviceRepository deviceRepository;

    @Override
    public long create(Permissible executor, Device entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<Device> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, Device entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<Device> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return super.getAll(executor);
    }

    public DeviceService(DeviceRepository repository, PermissionService permissionService) {
        super(repository, permissionService);
        this.deviceRepository = repository;
    }

    public Optional<Device> getDeviceBySerial(Permissible executor, String serial) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByDeviceSerial(serial);
    }

    @Override
    public Optional<Device> getDeviceByInventory(Permissible executor, String inventory) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByDeviceInventory(inventory);
    }

    public List<Device> getDevicesByTypeId(Permissible executor, long typeId) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByTypeId(typeId);
    }

    public List<Device> getDevicesByStatus(Permissible executor, String status) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByStatus(status);
    }

    public List<Device> getDevicesByIp(Permissible executor, String ip) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByIp(ip);
    }

    public List<Device> getDevicesByOsId(Permissible executor, long osId) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "device.read");
        return deviceRepository.findByOsId(osId);
    }
}