package it.polimi.ingsw.is26am41.Network.Client.CModel;

import java.io.Serializable;
import java.util.Observer;

public record GameInfo(int gameId, int finalPlayers, int currentPlayers) implements Serializable {}
