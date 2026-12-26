package dev.guardians.modelmend.core;

import java.io.File;

/** Hooks implemented by each Minecraft version part. */
public interface Bridge {
    File gameDir();

    Object settings(Object parent);

    void reloadResources();
}
