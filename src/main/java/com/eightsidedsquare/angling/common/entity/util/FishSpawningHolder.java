package com.eightsidedsquare.angling.common.entity.util;

/** Implemented by every {@link AbstractFish} through a mixin. */
public interface FishSpawningHolder {
    FishSpawningComponent angling$getFishSpawning();
}
