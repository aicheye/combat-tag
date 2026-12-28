package name.modid.access;

public interface ServerPlayerAccess {
    boolean combat_tag$inCombat();
    void combat_tag$setCombat(boolean combat);
    int combat_tag$getTicks();
    void combat_tag$setTicks(int ticks);
    float combat_tag$getProgress();
    boolean combat_tag$isWarned();
    void combat_tag$setWarned(boolean warned);
}
