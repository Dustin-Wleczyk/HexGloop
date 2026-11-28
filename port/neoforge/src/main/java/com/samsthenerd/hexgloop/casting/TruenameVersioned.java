package com.samsthenerd.hexgloop.casting;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface TruenameVersioned {
    @Nullable UUID hexgloop$getTruenameVersion();

    void hexgloop$setTruenameVersion(@Nullable UUID version);
}
