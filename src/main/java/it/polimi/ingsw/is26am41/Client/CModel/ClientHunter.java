package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientHunter extends ClientCardRow.ClientCharacter {
    private final boolean hasHam;

    public ClientHunter(int id, Era era, boolean hasHam) {
        super(id, era);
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
    }

