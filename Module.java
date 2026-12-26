package mixed;

public enum Module {
    PLAYER_ESP("Player ESP"),
    TRACERS("Player Tracers"),
    BLOCK_ESP("Block ESP"),
    STORAGE_ESP("Storage ESP"),
    SUS_CHUNKS("Suspicious Chunks"),
    FULLBRIGHT("Fullbright"),
    FLY("Fly"),
    SPRINT("Auto Sprint"),
    FREECAM("Freecam");

    public final String label;
    public boolean on;

    Module(String label) { this.label = label; }
}
