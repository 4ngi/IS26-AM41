package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;


/**
 * Client-side representation of the Hunter character.
 */
public class ClientHunter extends ClientCardRow.ClientCharacter {
    private final boolean hasHam;

    /**
     * Creates a Hunter character card.
     *
     * @param id unique identifier of the character
     * @param era era associated with the character
     * @param characterType type of the character
     * @param hasHam whether the Hunter provides the ham effect
     */
    public ClientHunter(int id, Era era, String characterType, boolean hasHam) {
        super(id, era, characterType);
        this.hasHam = hasHam;
    }

    /**
     * Indicates whether this Hunter provides the ham effect.
     *
     * @return {@code true} if the Hunter has ham
     */
    public boolean hasHam() {
        return hasHam;
    }

    /**
     * Adds this Hunter to the player's tribe and applies its food effect when available.
     *
     * @param p player whose tribe receives the Hunter
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementHunterCount();

        if (hasHam) {
            p.addFood(tribe.getHunterCount());
        }
    }

    // added details shown in Cli
    /**
     * Returns the additional client-visible details of this character.
     *
     * @return {@code "ham"} when the Hunter has the ham effect, otherwise an empty string
     */
    @Override
    public String getCliDetails() { return hasHam() ? "ham": ""; }
    }

