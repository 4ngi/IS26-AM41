package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientShaman extends ClientCardRow.ClientCharacter {
    private final int stars;

    /**
     * Creates a Shaman character card.
     *
     * @param id unique identifier of the character
     * @param era era associated with the character
     * @param characterType type of the character
     * @param stars number of stars provided by the Shaman
     */
    public ClientShaman(int id,
                  Era era,
                  String characterType,
                  int stars) {

        super(id, era,characterType);
        this.stars = stars;
    }

    /**
     * Returns the number of stars provided by this Shaman.
     *
     * @return Shaman star count
     */
    public int getStars() {
        return stars;
    }

    /**
     * Adds this Shaman to the player's tribe and applies its star effect.
     *
     * @param p player whose tribe receives the Shaman
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addShamanStars(stars);
        tribe.incrementShamanCount();
    }

    /**
     * Returns the client-visible star details of this character.
     *
     * @return formatted Shaman star details
     */
    // added details shown in Cli
    @Override
    public String getCliDetails() { return "stars: " + stars; }
}
