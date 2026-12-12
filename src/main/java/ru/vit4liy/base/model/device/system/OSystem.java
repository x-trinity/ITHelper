package ru.vit4liy.base.model.device.system;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ru.vit4liy.base.bus.ObjectEntity;
import ru.vit4liy.base.bus.services.OSystemBusService;
import ru.vit4liy.base.distribution.PrimaryId;
import ru.vit4liy.base.distribution.UniqueValueIdentifier;
import ru.vit4liy.rsc.entity.DatabaseEntity;
import java.util.Objects;

@ObjectEntity(serviceInterface = OSystemBusService.class)
public class OSystem implements DatabaseEntity {
    @PrimaryId private long id;
    @UniqueValueIdentifier private String displayName;

    @JsonIgnore
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        OSystem oSystem = (OSystem) object;
        return id == oSystem.id && Objects.equals(displayName, oSystem.displayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, displayName);
    }
}