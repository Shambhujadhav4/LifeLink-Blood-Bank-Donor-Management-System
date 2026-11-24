package com.lifelink.inventory.model;

public enum ComponentType {
    WHOLE_BLOOD(35, 450),
    RED_BLOOD_CELLS(42, 300),
    PLASMA(365, 250),
    PLATELETS(5, 50),
    CRYOPRECIPITATE(365, 20);

    private final int shelfLifeDays;
    private final int defaultVolumeMl;

    ComponentType(int shelfLifeDays, int defaultVolumeMl) {
        this.shelfLifeDays = shelfLifeDays;
        this.defaultVolumeMl = defaultVolumeMl;
    }

    public int getShelfLifeDays() {
        return shelfLifeDays;
    }

    public int getDefaultVolumeMl() {
        return defaultVolumeMl;
    }
}
