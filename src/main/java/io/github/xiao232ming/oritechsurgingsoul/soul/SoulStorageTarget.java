package io.github.xiao232ming.oritechsurgingsoul.soul;

/** Optional directional adapter hook used by Soul Pipe transfer code. */
public interface SoulStorageTarget extends SoulStorage {
    default int insertFromPipe(int amount) {
        return insertSouls(amount);
    }

    default int extractFromPipe(int amount) {
        return extractSouls(amount);
    }
}
