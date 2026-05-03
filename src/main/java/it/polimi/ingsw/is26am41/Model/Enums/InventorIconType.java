package it.polimi.ingsw.is26am41.Model.Enums;

public enum InventorIconType {

    LEAF(0, "🌿"),

    ARROW(1, "\uD83C\uDFF9"),

    HOOK(2, "\uD83E\uDE9D"),

    NECKLACE(3, "\uD83D\uDCFF"),

    BOWL(4, "\uD83E\uDD63"),

    ROPE(5, "\uD83E\uDD68"),

    /** Icon 6 - flower / plant */
    FLOWER(6, "\uD83C\uDF38"),

    PENCIL(7, "\uD83D\uDD8A\uFE0F"),

    STARFISH(8, "\uD83E\uDEB8"),

    BREAD(9,"\uD83E\uDED3");

    private final int id;
    private final String symbol;

    InventorIconType(int id, String symbol) {
        this.id = id;
        this.symbol = symbol;
    }

    public int getId() {
        return id;
    }
    public String getSymbol() { return symbol; }

    public static InventorIconType fromId(int id) {
        for (InventorIconType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown InventorIconType id: " + id);
    }
}