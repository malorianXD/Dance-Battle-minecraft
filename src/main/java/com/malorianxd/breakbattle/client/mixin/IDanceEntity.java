package com.malorianxd.breakbattle.client.mixin;

public interface IDanceEntity {
    boolean breakbattle$isDancing();
    int breakbattle$danceState();
    void breakbattle$setDance(boolean dancing, int state);
}
