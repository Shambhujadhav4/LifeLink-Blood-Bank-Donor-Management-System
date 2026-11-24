package com.lifelink.inventory.model;

import com.lifelink.common.model.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "stock_threshold", uniqueConstraints = {
        @UniqueConstraint(name = "uq_stock_threshold_combo", columnNames = {"blood_group", "rh_factor", "component_type"})
})
public class StockThreshold extends BaseEntity {

    @Column(name = "blood_group", nullable = false, length = 5)
    private String bloodGroup;

    @Column(name = "rh_factor", nullable = false, length = 10)
    private String rhFactor;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 30)
    private ComponentType componentType;

    @Column(name = "minimum_units", nullable = false)
    private int minimumUnits = 5;

    public StockThreshold() {
    }

    public StockThreshold(String bloodGroup, String rhFactor, ComponentType componentType, int minimumUnits) {
        this.bloodGroup = bloodGroup;
        this.rhFactor = rhFactor;
        this.componentType = componentType;
        this.minimumUnits = minimumUnits;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getRhFactor() {
        return rhFactor;
    }

    public void setRhFactor(String rhFactor) {
        this.rhFactor = rhFactor;
    }

    public ComponentType getComponentType() {
        return componentType;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }

    public int getMinimumUnits() {
        return minimumUnits;
    }

    public void setMinimumUnits(int minimumUnits) {
        this.minimumUnits = minimumUnits;
    }
}
