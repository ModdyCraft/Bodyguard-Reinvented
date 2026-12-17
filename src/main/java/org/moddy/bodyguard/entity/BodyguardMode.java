package org.moddy.bodyguard.entity;

import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;

public enum BodyguardMode implements StringRepresentable {
    FOLLOW(0, "follow"),
    STAY(1, "stay"),
    PASSIVE(2, "passive"),
    PATROL(3, "patrol");

    private static final IntFunction<BodyguardMode> BY_ID = ByIdMap.continuous(
            BodyguardMode::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
    );

    private final int id;
    private final String name;

    BodyguardMode(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return this.id;
    }

    public BodyguardMode next() {
        return switch (this) {
            case FOLLOW -> PATROL;
            case PATROL -> STAY;
            case STAY -> PASSIVE;
            case PASSIVE -> FOLLOW;
        };
    }

    public String getTranslationKey() {
        return "message.bodyguard.mode." + this.name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }

    public static BodyguardMode byId(int id) {
        return BY_ID.apply(id);
    }
}
