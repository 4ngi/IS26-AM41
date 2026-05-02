package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

import java.io.Serializable;
import java.util.List;
import java.util.Observer;

public record GameInfo(int gameId, int finalPlayers, int currentPlayers, List<Totem> availableTotems) implements Serializable {}
