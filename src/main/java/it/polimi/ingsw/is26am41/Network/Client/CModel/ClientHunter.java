package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientHunter extends ClientCardRow.ClientCharacter {
    private final boolean hasHam;

    public ClientHunter(int id, Era era, String characterType, boolean hasHam) {
        super(id, era, characterType);
        this.hasHam = hasHam;
    }

    public boolean hasHam() {
        return hasHam;
    }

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
    @Override public String getCliDetails() { return hasHam() ? "ham": ""; }
    }

