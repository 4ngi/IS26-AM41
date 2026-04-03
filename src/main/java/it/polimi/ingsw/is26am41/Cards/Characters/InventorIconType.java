package it.polimi.ingsw.is26am41.Cards.Characters;

public enum InventorIconType {

    LEAF(0),

    ARROW(1),

    HOOK(2),

    NECKLACE(3),

    BOWL(4),

    ROPE(5),

    /** Icon 6 - flower / plant */
    FLOWER(6),

    PENCIL(7),

    STARFISH(8),

    BREAD(9);

    private final int id;

    InventorIconType(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static InventorIconType fromId(int id) {
        for (InventorIconType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown InventorIconType id: " + id);
    }
}