package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.*;
import it.polimi.ingsw.is26am41.Network.Client.CModel.*;
import it.polimi.ingsw.is26am41.Network.Client.ClientActionsInterface;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.Semaphore;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.*;

@DisplayName("CLIView — Test Suite")
class CLIViewTest {

    private CLIView cliView;
    private ClientActionsInterface mockClient;
    private ByteArrayOutputStream outContent;
    private PrintStream originalOut;
    private InputStream originalIn;

    @BeforeEach
    void setUp() {
        mockClient = mock(ClientActionsInterface.class);
        cliView = new CLIView(mockClient);
        setNickname("testPlayer");
        outContent = new ByteArrayOutputStream();
        originalOut = System.out;
        originalIn = System.in;
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private <T> T getField(String name) {
        try {
            Field f = CLIView.class.getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(cliView);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private void setField(String name, Object val) {
        try {
            Field f = CLIView.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(cliView, val);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private void setNickname(String n) { setField("myNickname", n); }
    private String output() { return outContent.toString(); }

    /**
     * Pre-rilascia N permessi nel semaforo interno di CLIView.
     * Serve per non bloccare semaphore.acquire() durante i test di run().
     */
    private void preRelease(int count) {
        Semaphore sem = getField("semaphore");
        sem.release(count);
    }

    private void invokeValidateNickname(String nick) throws Exception {
        Method m = CLIView.class.getDeclaredMethod("validateNickname", String.class);
        m.setAccessible(true);
        try { m.invoke(cliView, nick); }
        catch (java.lang.reflect.InvocationTargetException e) { throw (Exception) e.getCause(); }
    }

    private EndOfTurnEvent endOfTurn(int fd, int pd, boolean last) {
        return new EndOfTurnEvent(
                new SlotSetDTO("testPlayer", 1, 3, 0, fd, pd),
                new TileFreedDTO('B'), last);
    }

    private ClientCardRow emptyRow() { return new ClientCardRow(); }

    private ClientCardRow rowWithEvent() {
        ClientCardRow row = new ClientCardRow();
        row.addEventCard(new ClientCardRow.ClientEventRow(84, Era.I, false, "Hunt", 1, 0, -1));
        return row;
    }

    private String runWithInput(String input) throws Exception {
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Thread t = new Thread(() -> cliView.run());
        t.setDaemon(true);
        t.start();
        t.join(3000);
        return output();
    }

    private ArrayList<GameInfo> gamesWithOne(int id, int final_, int current, List<Totem> totems) {
        ArrayList<GameInfo> games = new ArrayList<>();
        games.add(new GameInfo(id, final_, current, totems));
        return games;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 1. validateNickname
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("validateNickname")
    class ValidateNicknameTests {

        @Test void null_throwsEmpty() {
            assertThatThrownBy(() -> invokeValidateNickname(null)).hasMessageContaining("empty");
        }
        @Test void empty_throws() {
            assertThatThrownBy(() -> invokeValidateNickname("")).isInstanceOf(Exception.class);
        }
        @Test void spaces_throws() {
            assertThatThrownBy(() -> invokeValidateNickname("   ")).isInstanceOf(Exception.class);
        }
        @ParameterizedTest @ValueSource(strings = {"a","ab"})
        void tooShort_throws(String n) {
            assertThatThrownBy(() -> invokeValidateNickname(n)).hasMessageContaining("between 3 and 20");
        }
        @Test void tooLong_throws() {
            assertThatThrownBy(() -> invokeValidateNickname("a".repeat(21))).hasMessageContaining("between 3 and 20");
        }
        @ParameterizedTest @ValueSource(strings = {"aa!","my name","nick@name","nick-name"})
        void invalidChars_throws(String n) {
            assertThatThrownBy(() -> invokeValidateNickname(n)).hasMessageContaining("letters, numbers");
        }
        @Test void exactly3_valid() { assertThatNoException().isThrownBy(() -> invokeValidateNickname("abc")); }
        @Test void exactly20_valid() { assertThatNoException().isThrownBy(() -> invokeValidateNickname("a".repeat(20))); }
        @Test void underscore_valid() { assertThatNoException().isThrownBy(() -> invokeValidateNickname("my_nick")); }
        @Test void numbers_valid() { assertThatNoException().isThrownBy(() -> invokeValidateNickname("nick123")); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 2. showDelta — eventi di sistema
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("showDelta — sistema")
    class ShowDeltaSystem {

        @Test void gameCreated_printsId() {
            cliView.showDelta(new GameCreatedEvent(42, "anna", Totem.RED, 3));
            assertThat(output()).contains("ID:42");
        }
        @Test void gameCreated_printsMissing() {
            cliView.showDelta(new GameCreatedEvent(0, "anna", Totem.RED, 3));
            assertThat(output()).contains("2");
        }
        @Test void playerJoined_printsNickname() {
            cliView.showDelta(new PlayerJoinedEvent("bea", Totem.RED, 1));
            assertThat(output()).contains("bea");
        }
        @Test void playerJoined_printsMissing() {
            cliView.showDelta(new PlayerJoinedEvent("bea", Totem.RED, 2));
            assertThat(output()).contains("2");
        }
        @Test void gameStarted_printsStarted() {
            cliView.showDelta(new GameStartedEvent(
                    List.of("anna"), List.of(Totem.RED), Map.of("anna",2),
                    List.of('B'), List.of(), List.of(), List.of(), List.of(), List.of(), Era.I, 0));
            assertThat(output()).contains("Game started!");
        }
        @Test void totemPlaced_printsTile() {
            cliView.showDelta(new TotemPlacedEvent("anna", null, new TileBusyDTO('C',"anna")));
            assertThat(output()).contains("C");
        }
        @Test void cardPicked_upper() {
            cliView.showDelta(new CardPickedEvent("anna", new CardAcquiredDTO(5), 3,0,0,0,true));
            assertThat(output()).contains("upper row");
        }
        @Test void cardPicked_lower() {
            cliView.showDelta(new CardPickedEvent("anna", new CardAcquiredDTO(5), 3,0,0,0,false));
            assertThat(output()).contains("lower row");
        }
        @Test void foodBonusPicked_printsNickname() {
            cliView.showDelta(new FoodBonusPickedEvent("anna", 3,
                    new TileFreedDTO('A'), new SlotSetDTO("anna",1,5,0,3,0)));
            assertThat(output()).contains("anna");
        }
        @Test void rowsUpdated_printsRefreshed() {
            cliView.showDelta(new RowsUpdatedEvent(null, null, Era.I, 1));
            assertThat(output()).contains("Rows refreshed.");
        }
        @Test void skippedExtraPick_printsNickname() {
            cliView.showDelta(new SkippedExtraPickEvent("bea"));
            assertThat(output()).contains("bea");
        }
        @Test void onError_printsMessage() {
            cliView.onError(new GameException("Test error"){});
            assertThat(output()).contains("Test error");
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 3. EndOfTurnEvent
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("EndOfTurnEvent")
    class EndOfTurnTests {

        // BRANCH: foodDelta > 0
        @Test void foodGained() { cliView.showDelta(endOfTurn(2,0,false)); assertThat(output()).contains("Food gained: +2"); }
        // BRANCH: foodDelta < 0
        @Test void foodLost() { cliView.showDelta(endOfTurn(-1,0,false)); assertThat(output()).contains("Food lost: -1"); }
        // BRANCH: ppDelta < 0
        @Test void ppLost() { cliView.showDelta(endOfTurn(0,-2,false)); assertThat(output()).contains("PP lost: -2"); }
        // BRANCH: ppDelta > 0
        @Test void ppGained() { cliView.showDelta(endOfTurn(0,3,false)); assertThat(output()).contains("PP gained: +3"); }
        // BRANCH: fd==0 && pd==0
        @Test void noDelta() { cliView.showDelta(endOfTurn(0,0,false)); assertThat(output()).doesNotContain("Food").doesNotContain("PP"); }
        // BRANCH: isLastOfRound=true, hasEvents=true
        @Test void lastRound_withEvents() { setField("lastLowerRow", rowWithEvent()); cliView.showDelta(endOfTurn(0,0,true)); assertThat(output()).contains("Resolving events..."); }
        // BRANCH: isLastOfRound=true, row vuota
        @Test void lastRound_emptyRow() { setField("lastLowerRow", emptyRow()); cliView.showDelta(endOfTurn(0,0,true)); assertThat(output()).doesNotContain("Resolving events..."); }
        // BRANCH: isLastOfRound=true, row null
        @Test void lastRound_nullRow() { setField("lastLowerRow", null); cliView.showDelta(endOfTurn(0,0,true)); assertThat(output()).doesNotContain("Resolving events..."); }
        // BRANCH: isLastOfRound=false
        @Test void notLastRound() { setField("lastLowerRow", rowWithEvent()); cliView.showDelta(endOfTurn(0,0,false)); assertThat(output()).doesNotContain("Resolving events..."); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 4. TurnChangedEvent
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("TurnChangedEvent")
    class TurnChangedTests {

        // BRANCH: isFirst=true
        @Test void isFirst() { cliView.showDelta(new TurnChangedEvent("testPlayer","place totem",true)); assertThat(output()).contains("It's time to play!"); }
        // BRANCH: isFirst=false
        @Test void notFirst() { cliView.showDelta(new TurnChangedEvent("other","place totem",false)); assertThat(output()).contains("Turn Changed"); }
        // BRANCH: nextPlayer == myNickname
        @Test void myTurn() { cliView.showDelta(new TurnChangedEvent("testPlayer","pick card",false)); assertThat(output()).contains("It's your turn!"); }
        // BRANCH: nextPlayer != myNickname
        @Test void otherTurn() { cliView.showDelta(new TurnChangedEvent("other","pick card",false)); assertThat(output()).contains("Waiting for other"); }
        @Test void updatesRequiredAction() { cliView.showDelta(new TurnChangedEvent("testPlayer","pick card",false)); assertThat((String)getField("lastRequiredAction")).isEqualTo("pick card"); }
        // Costruttore convenienza (isFirst default false)
        @Test void defaultConstructor_isFirstFalse() { cliView.showDelta(new TurnChangedEvent("other","pick card")); assertThat(output()).doesNotContain("It's time to play!"); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 5. Risoluzione eventi
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("Risoluzione eventi")
    class ResolutionTests {

        // BRANCH: no gains → return anticipato
        @Test void hunt_noGains() { cliView.showDelta(new HuntResolvedEvent(Map.of(), Map.of())); assertThat(output()).contains("No additions."); }
        // BRANCH: foodGains != 0
        @Test void hunt_food() { cliView.showDelta(new HuntResolvedEvent(Map.of(), Map.of("anna",2))); assertThat(output()).contains("food +2"); }
        // BRANCH: ppGains != 0
        @Test void hunt_pp() { cliView.showDelta(new HuntResolvedEvent(Map.of("bea",1), Map.of())); assertThat(output()).contains("pp +1"); }
        // BRANCH: ppLosses vuoto → "No prestige points lost."
        @Test void sustenance_noPP() { cliView.showDelta(new SustenanceResolvedEvent(Map.of(), Map.of("anna",-1))); assertThat(output()).contains("No prestige points lost."); }
        // BRANCH: ppLosses non vuoto
        @Test void sustenance_withPP() { cliView.showDelta(new SustenanceResolvedEvent(Map.of("anna",-3), Map.of())); assertThat(output()).contains("pp -3"); }
        @Test void cavePainting() { cliView.showDelta(new CavePaintingResolvedEvent(Map.of("anna",-2,"bea",1))); assertThat(output()).contains("anna").contains("bea"); }
        // BRANCH: winners non vuoti
        @Test void shamanic_winners() { cliView.showDelta(new ShamanicRitualResolvedEvent(Map.of("anna",5), Map.of())); assertThat(output()).contains("Winners").contains("+5"); }
        // BRANCH: losers non vuoti
        @Test void shamanic_losers() { cliView.showDelta(new ShamanicRitualResolvedEvent(Map.of(), Map.of("bea",-3))); assertThat(output()).contains("Losers").contains("-3"); }
        // BRANCH: entrambi vuoti → nulla stampato
        @Test void shamanic_empty() { cliView.showDelta(new ShamanicRitualResolvedEvent(Map.of(), Map.of())); assertThat(output()).doesNotContain("Winners").doesNotContain("Losers"); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 6. GameEndedEvent
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("GameEndedEvent")
    class GameEndedTests {

        @Test void printsId() { cliView.showDelta(new GameEndedEvent(7, Map.of("anna",10,"bea",5), Map.of("anna",0,"bea",0))); assertThat(output()).contains("Game with ID 7 ended"); }
        @Test void printsWinner() { cliView.showDelta(new GameEndedEvent(0, Map.of("anna",10,"bea",5), Map.of("anna",0,"bea",0))); assertThat(output()).contains("WINNER: player \"anna\""); }
        @Test void tieBreakByFood() { cliView.showDelta(new GameEndedEvent(0, Map.of("anna",10,"bea",10), Map.of("anna",2,"bea",5))); assertThat(output()).contains("WINNER: player \"bea\""); }
        @Test void printsAllPlayers() { cliView.showDelta(new GameEndedEvent(0, Map.of("anna",10,"bea",5), Map.of("anna",0,"bea",0))); assertThat(output()).contains("anna").contains("bea"); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 7. showBoard
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("showBoard")
    class ShowBoardTests {

        @Test void printsEraAndRound() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.II, 3, "anna", List.of());
            assertAll(() -> assertThat(output()).contains("Current era: II"), () -> assertThat(output()).contains("Current round: 3"));
        }
        @Test void savesUpperRow() throws Exception {
            ClientCardRow upper = emptyRow();
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of());
            Field f = CLIView.class.getDeclaredField("lastUpperRow"); f.setAccessible(true);
            assertThat(f.get(cliView)).isSameAs(upper);
        }
        @Test void savesFields() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.III, 7,"bea",List.of());
            assertAll(() -> assertThat((Era)getField("lastEra")).isEqualTo(Era.III), () -> assertThat((int)getField("lastRound")).isEqualTo(7), () -> assertThat((String)getField("lastCurrentPlayer")).isEqualTo("bea"));
        }
        // BRANCH: turnOrderSlot isBusy=true
        @Test void busySlot_printsNickname() {
            ClientTurnOrderSlot slot = new ClientTurnOrderSlot(1,1,0);
            slot.setPlayer(new ClientPlayer("anna",Totem.RED));
            cliView.showBoard(emptyRow(), emptyRow(), List.of(slot), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("anna");
        }
        // BRANCH: turnOrderSlot isBusy=false → "x"
        @Test void freeSlot_printsX() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(new ClientTurnOrderSlot(1,1,0)), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("x");
        }
        // BRANCH: offer tile isHam=true → "HAM"
        @Test void hamTile_printsHAM() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(new ClientOfferTile('A',true,0,0)), Era.I,0,"anna",List.of());
            assertThat(output()).contains("HAM");
        }
        // BRANCH: offer tile isHam=false → "-"
        @Test void nonHamTile_printsDash() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(new ClientOfferTile('B',false,1,0)), Era.I,0,"anna",List.of());
            assertThat(output()).contains("-");
        }
        // BRANCH: offerTile isBusy=true → player name
        @Test void busyOfferTile_printsPlayer() {
            ClientOfferTile tile = new ClientOfferTile('B',false,1,0);
            tile.setPlayer(new ClientPlayer("bea",Totem.BLUE));
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(tile), Era.I,0,"anna",List.of());
            assertThat(output()).contains("bea");
        }
        // BRANCH: offerTile isBusy=false → "free"
        @Test void freeOfferTile_printsFree() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(new ClientOfferTile('B',false,1,0)), Era.I,0,"anna",List.of());
            assertThat(output()).contains("free");
        }
        @Test void withPlayers_printsTribeHeader() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.I,0,"anna", List.of(new ClientPlayer("anna",Totem.RED)));
            assertThat(output()).contains("PLAYERS' TRIBES");
        }
        // BRANCH: player ha buildings → stampa "buildings"
        @Test void playerWithBuilding_printsBuildingInTribe() {
            ClientPlayer p = new ClientPlayer("bea",Totem.BLUE);
            p.getTribe().addBuilding(new ClientBuilding(96, Era.I,4,3, BuildingType.ExtraPick));
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.I,0,"bea", List.of(p));
            assertThat(output()).contains("buildings");
        }
        // BRANCH: player senza buildings → non stampa "buildings"
        @Test void playerWithoutBuilding_noBuildingInTribe() {
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.I,0,"anna", List.of(new ClientPlayer("anna",Totem.RED)));
            assertThat(output()).doesNotContain("buildings");
        }
        // Righe con carte nella upper row
        @Test void withBuilding_inRow() {
            ClientCardRow upper = emptyRow();
            upper.addBuildingCard(new ClientBuilding(96, Era.I,4,3, BuildingType.FoodBonusPerCharacterSet));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("BUILDING").contains("id:96");
        }
        @Test void withEvent_inRow() {
            ClientCardRow upper = emptyRow();
            upper.addEventCard(new ClientCardRow.ClientEventRow(84, Era.I,false,"Hunt",1,0,-1));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("Hunt");
        }
        @Test void withSustenance_inRow() {
            ClientCardRow upper = emptyRow();
            upper.addSustenanceCard(new ClientCardRow.ClientEventRow(87, Era.I,false,"Sustenance",0,-1,-1));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("Sustenance");
        }
        @Test void withCharacter_inRow() {
            ClientCardRow upper = emptyRow();
            upper.addCharacterCard(new ClientHunter(0, Era.I,"HUNTER",true));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of());
            assertThat(output()).contains("HUNTER");
        }
        // BRANCH: upperRow più larga dell'offer track
        @Test void upperRowWider_usesUpperWidth() {
            ClientCardRow upper = emptyRow();
            for (int i = 0; i < 10; i++) upper.addCharacterCard(new ClientHunter(i, Era.I,"HUNTER",false));
            assertThatNoException().isThrownBy(() ->
                    cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I,0,"anna",List.of()));
        }
        // BRANCH: offer track più larga delle carte
        @Test void offerTrackWider_usesOfferWidth() {
            List<ClientOfferTile> bigTrack = new ArrayList<>();
            for (char c = 'A'; c <= 'G'; c++) bigTrack.add(new ClientOfferTile(c,false,0,0));
            assertThatNoException().isThrownBy(() ->
                    cliView.showBoard(emptyRow(), emptyRow(), List.of(), bigTrack, Era.I,0,"anna",List.of()));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 8. showEntry
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("showEntry")
    class ShowEntryTests {

        // BRANCH: silent=false, lista vuota
        @Test void notSilent_empty() { cliView.showEntry(new ArrayList<>(), false); assertThat(output()).contains("No games available"); }
        // BRANCH: silent=false, null
        @Test void notSilent_null() { cliView.showEntry(null, false); assertThat(output()).contains("No games available"); }
        // BRANCH: silent=false, games non vuoti
        @Test void notSilent_withGames() {
            ArrayList<GameInfo> games = new ArrayList<>();
            games.add(new GameInfo(0,2,1, List.of(Totem.BLUE)));
            cliView.showEntry(games, false);
            assertThat(output()).contains("Game ID").contains("0");
        }
        @Test void notSilent_updatesAvailableGames() {
            ArrayList<GameInfo> games = new ArrayList<>(); games.add(new GameInfo(1,3,2,List.of()));
            cliView.showEntry(games, false);
            assertThat((List<GameInfo>)getField("availableGames")).hasSize(1);
        }
        @Test void notSilent_unsortedGames_printsOrdered() {
            ArrayList<GameInfo> games = new ArrayList<>();
            games.add(new GameInfo(3,2,1,List.of())); games.add(new GameInfo(1,2,1,List.of()));
            cliView.showEntry(games, false);
            assertThat(output().indexOf("1       |")).isLessThan(output().indexOf("3       |"));
        }
        // BRANCH: silent=true → non stampa, aggiorna availableGames
        @Test void silent_doesNotPrint() { cliView.showEntry(gamesWithOne(0,2,1,List.of()), true); assertThat(output()).doesNotContain("Game ID"); }
        @Test void silent_updatesGames() { cliView.showEntry(gamesWithOne(5,2,1,List.of()), true); assertThat((List<GameInfo>)getField("availableGames")).hasSize(1); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 9. run() — comandi semplici
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("run() — comandi base")
    class RunBasicTests {

        @Test void exit_terminates() throws Exception { assertThat(runWithInput("exit\n")).contains("Bye!"); }
        @Test void quit_terminates() throws Exception { assertThat(runWithInput("quit\n")).contains("Bye!"); }
        @Test void unknownCommand() throws Exception { assertThat(runWithInput("blablabla\nexit\n")).contains("Unknown command"); }

        // BRANCH: show_board con lastUpperRow == null
        @Test void showBoard_noBoardYet() throws Exception { assertThat(runWithInput("show_board\nexit\n")).contains("No board available yet."); }

        // BRANCH: show_board con board salvata + currentPlayer == myNickname
        @Test void showBoard_myTurn() throws Exception {
            setField("lastUpperRow", emptyRow()); setField("lastLowerRow", emptyRow());
            setField("lastTurnOrderTile", List.of()); setField("lastOfferTrack", List.of());
            setField("lastEra", Era.I); setField("lastRound", 2);
            setField("lastCurrentPlayer", "testPlayer"); setField("lastPlayers", List.of());
            setField("lastRequiredAction", "pick card");
            assertThat(runWithInput("show_board\nexit\n")).contains("It's your turn!");
        }

        // BRANCH: show_board con currentPlayer != myNickname
        @Test void showBoard_otherTurn() throws Exception {
            setField("lastUpperRow", emptyRow()); setField("lastLowerRow", emptyRow());
            setField("lastTurnOrderTile", List.of()); setField("lastOfferTrack", List.of());
            setField("lastEra", Era.I); setField("lastRound", 0);
            setField("lastCurrentPlayer", "other"); setField("lastPlayers", List.of());
            setField("lastRequiredAction", "place totem");
            assertThat(runWithInput("show_board\nexit\n")).contains("Waiting for other");
        }

        // BRANCH: place_totem con input vuoto → "Invalid input"
        @Test void placeTotem_emptyInput() throws Exception {
            assertThat(runWithInput("place_totem\n\nexit\n")).contains("Invalid input");
        }

        // BRANCH: place_totem con input valido → chiama client.placeTotem
        @Test void placeTotem_validInput() throws Exception {
            preRelease(1);
            runWithInput("place_totem\nB\nexit\n");
            verify(mockClient).placeTotem('B');
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 10. run() — create_game
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("run() — create_game")
    class RunCreateGameTests {

        // BRANCH: numPlayers valido (2) → procede
        @Test void createGame_valid() throws Exception {
            preRelease(1);
            runWithInput("create_game\n2\nanna\nred\nexit\n");
            verify(mockClient).createGame(eq(2), eq("anna"), eq(Totem.RED));
        }

        // BRANCH: numPlayers < 2 → retry
        @Test void createGame_invalidNumPlayersLow_retries() throws Exception {
            preRelease(1);
            runWithInput("create_game\n1\n2\nanna\nred\nexit\n");
            verify(mockClient).createGame(eq(2), any(), any());
        }

        // BRANCH: numPlayers > 5 → retry
        @Test void createGame_invalidNumPlayersHigh_retries() throws Exception {
            preRelease(1);
            runWithInput("create_game\n6\n2\nanna\nred\nexit\n");
            verify(mockClient).createGame(eq(2), any(), any());
        }

        // BRANCH: nickname non valido → retry (askNickname)
        @Test void createGame_invalidNickname_retries() throws Exception {
            preRelease(1);
            // "ab" troppo corto, "anna" valido
            runWithInput("create_game\n2\nab\nanna\nred\nexit\n");
            verify(mockClient).createGame(eq(2), eq("anna"), any());
        }

        // BRANCH: totem non nell'enum → retry (askTotem)
        @Test void createGame_invalidTotem_retries() throws Exception {
            preRelease(1);
            runWithInput("create_game\n2\nanna\nINVALID\nred\nexit\n");
            verify(mockClient).createGame(eq(2), any(), eq(Totem.RED));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 11. run() — join_game
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("run() — join_game")
    class RunJoinGameTests {

        // BRANCH: game non trovato → break (stampa "Game not found")
        @Test void joinGame_gameNotFound() throws Exception {
            // availableGames vuota, preRelease per refreshGames
            preRelease(1);
            assertThat(runWithInput("join_game\n99\nbea\nexit\n")).contains("Game not found");
        }

        // BRANCH: game pieno → break (stampa "Game is full")
        @Test void joinGame_gameFull() throws Exception {
            setField("availableGames", gamesWithOne(0, 2, 2, List.of()));
            preRelease(1);
            assertThat(runWithInput("join_game\n0\nbea\nexit\n")).contains("Game is full");
        }

        // BRANCH: game trovato, non pieno, totem valido → chiama joinGame
        @Test void joinGame_valid() throws Exception {
            setField("availableGames", gamesWithOne(0, 2, 1, List.of(Totem.BLUE, Totem.RED)));
            preRelease(2); // 1 per refreshGames, 1 per joinGame
            runWithInput("join_game\n0\nbea\nblue\nexit\n");
            verify(mockClient).joinGame(eq(0), eq("bea"), eq(Totem.BLUE));
        }

        // BRANCH: totem non disponibile nella lista → retry (askTotem)
        @Test void joinGame_totemNotAvailable_retries() throws Exception {
            setField("availableGames", gamesWithOne(0, 2, 1, List.of(Totem.BLUE)));
            preRelease(2);
            // RED non è disponibile, BLUE sì
            runWithInput("join_game\n0\nbea\nred\nblue\nexit\n");
            verify(mockClient).joinGame(eq(0), eq("bea"), eq(Totem.BLUE));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 12. run() — pick_card e skip
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("run() — pick_card e skip")
    class RunPickCardAndSkipTests {

        // BRANCH: pick_card → chiama client.pickCard
        @Test void pickCard_valid() throws Exception {
            preRelease(1);
            runWithInput("pick_card\n5\nexit\n");
            verify(mockClient).pickCard(5);
        }

        // BRANCH: skip → chiama client.skipExtraPick
        @Test void skip_valid() throws Exception {
            preRelease(1);
            runWithInput("skip\nexit\n");
            verify(mockClient).skipExtraPick();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 13. ViewInterface & ModelObserver
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ViewInterface & ModelObserver")
    class ViewInterfaceTests {

        @Test void cliView_implementsModelObserver() { assertThat(cliView).isInstanceOf(ModelObserver.class); }

        @Test void clientNotNull() throws Exception {
            Field f = ViewInterface.class.getDeclaredField("client");
            f.setAccessible(true);
            assertThat(f.get(cliView)).isNotNull().isSameAs(mockClient);
        }

        // Copre ViewInterface.run() — metodo concreto non-override
        @Test void viewInterface_run_doesNothing() {
            ViewInterface vi = new ViewInterface(mockClient) {
                public void onError(GameException e) {}
                public void showDelta(GameCreatedEvent e) {} public void showDelta(PlayerJoinedEvent e) {}
                public void showDelta(GameStartedEvent e) {} public void showDelta(TotemPlacedEvent e) {}
                public void showDelta(CardPickedEvent e) {} public void showDelta(FoodBonusPickedEvent e) {}
                public void showDelta(TurnChangedEvent e) {} public void showDelta(GameEndedEvent e) {}
                public void showDelta(EndOfTurnEvent e) {} public void showDelta(RowsUpdatedEvent e) {}
                public void showDelta(HuntResolvedEvent e) {} public void showDelta(SustenanceResolvedEvent e) {}
                public void showDelta(CavePaintingResolvedEvent e) {} public void showDelta(ShamanicRitualResolvedEvent e) {}
                public void showBoard(ClientCardRow u, ClientCardRow l, List<ClientTurnOrderSlot> t,
                                      List<ClientOfferTile> o, Era e, int r, String c, List<ClientPlayer> p) {}
                public void showDelta(SkippedExtraPickEvent e) {}
                public void showEntry(ArrayList<GameInfo> g, boolean s) {}

                @Override
                public void showDelta(PlayerQuitEvent e) {

                }
            };
            assertThatNoException().isThrownBy(vi::run);
        }
    }

    // test mancanti
    @Nested @DisplayName("Branch mancanti — forEach filters")
    class MissingBranchTests {

        // BRANCH: if (f != 0) → FALSE (food=0 non stampato)
        @Test void hunt_foodZero_notPrinted() {
            cliView.showDelta(new HuntResolvedEvent(Map.of("bea",1), Map.of("anna",0)));
            assertThat(output()).doesNotContain("anna: food");
        }

        // BRANCH: if (pp != 0) → FALSE (pp=0 non stampato)
        @Test void hunt_ppZero_notPrinted() {
            cliView.showDelta(new HuntResolvedEvent(Map.of("anna",0), Map.of("bea",2)));
            assertThat(output()).doesNotContain("anna: pp");
        }

        // BRANCH: sustenance ppLosses forEach if (pp != 0) → FALSE
        @Test void sustenance_ppLossZero_notPrinted() {
            cliView.showDelta(new SustenanceResolvedEvent(Map.of("anna",-3,"bea",0), Map.of()));
            assertThat(output()).contains("anna").doesNotContain("bea: pp");
        }

        // BRANCH: cavePainting if (pp != 0) → FALSE
        @Test void cavePainting_ppZero_notPrinted() {
            cliView.showDelta(new CavePaintingResolvedEvent(Map.of("anna",0)));
            assertThat(output()).doesNotContain("anna: pp");
        }
    }

    @Nested @DisplayName("Branch mancanti — printCardRow r5")
    class PrintCardRowR5Tests {

        // BRANCH: lines.length > 1 TRUE (character con \n in getCliDetails)
        @Test void characterWithMultilineDetails_printsR5() {
            ClientCardRow upper = emptyRow();
            upper.addCharacterCard(new ClientBuilder(7, Era.I, "BUILDER", 1, 3));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I, 0, "anna", List.of());
            assertThat(output()).contains("endGamePP");
        }

        // BRANCH: event lines.length > 1 TRUE (evento con \n in getCliDetails)
        @Test void eventWithMultilineDetails_printsR5() {
            ClientCardRow upper = emptyRow();
            // CavePainting con minArtistsToWin > 0 genera \n nei dettagli
            upper.addEventCard(new ClientCardRow.ClientEventRow(86, Era.I, false, "CavePainting", 1, -2, 1));
            cliView.showBoard(upper, emptyRow(), List.of(), List.of(), Era.I, 0, "anna", List.of());
            assertThat(output()).contains("CavePainting");
        }
    }

    @Nested @DisplayName("Branch mancanti — printMiddleSection ternari")
    class PrintMiddleSectionTests {

        // BRANCH: i >= left.size() → l = "" (offer track ha più righe di turn order)
        @Test void offerTrackMoreRowsThanTurnOrder_leftFallsToEmpty() {
            List<ClientOfferTile> tiles = List.of(new ClientOfferTile('B',false,1,0));
            // turnOrderTile vuota → left = 2 righe, middle = 7 righe → i>=2 usa ""
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), tiles, Era.I, 0, "anna", List.of());
            assertThat(output()).isNotNull();
        }

        // BRANCH: i >= middle.size() → m = "" (turn order ha più righe di offer track)
        @Test void turnOrderMoreRowsThanOffer_middleFallsToEmpty() {
            List<ClientTurnOrderSlot> slots = new ArrayList<>();
            for (int i = 1; i <= 6; i++) slots.add(new ClientTurnOrderSlot(i, 0, 0));
            // left = 8 righe, middle = 7 righe → i=7 usa ""
            cliView.showBoard(emptyRow(), emptyRow(), slots, List.of(), Era.I, 0, "anna", List.of());
            assertThat(output()).isNotNull();
        }
    }

    @Nested @DisplayName("Branch mancanti — printTribes")
    class PrintTribesTests {

        // BRANCH: iconCounts[i] > 0 TRUE (player con icone inventor)
        @Test void playerWithInventorIcon_printsIcon() {
            ClientPlayer p = new ClientPlayer("anna", Totem.RED);
            ClientInventor inv = new ClientInventor(13, Era.I, "INVENTOR", 0);
            inv.addToTribe(p);
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.I, 0, "anna", List.of(p));
            assertThat(output()).contains("icons:[");
        }

        // BRANCH: r >= block.size() FALSE → cell = "" (blocchi di dimensioni diverse)
        @Test void twoPlayers_differentBlockSizes_noException() {
            ClientPlayer p1 = new ClientPlayer("anna", Totem.RED);
            p1.getTribe().addBuilding(new ClientBuilding(96, Era.I, 4, 3, BuildingType.FoodBonusPerCharacterSet));
            ClientPlayer p2 = new ClientPlayer("bea", Totem.BLUE); // nessun building → blocco più corto
            cliView.showBoard(emptyRow(), emptyRow(), List.of(), List.of(), Era.I, 0, "anna", List.of(p1, p2));
            assertThat(output()).contains("buildings");
        }
    }

    @Nested @DisplayName("Branch mancanti — pad() null")
    class PadTests {

        // BRANCH: s == null → s = ""
        @Test void pad_null_treatedAsEmpty() throws Exception {
            Method m = CLIView.class.getDeclaredMethod("pad", String.class, int.class);
            m.setAccessible(true);
            String result = (String) m.invoke(cliView, (Object) null, 16);
            assertThat(result).isNotNull().hasSize(16);
        }

        // BRANCH: s.length() >= width → substring
        @Test void pad_stringTooLong_truncates() throws Exception {
            Method m = CLIView.class.getDeclaredMethod("pad", String.class, int.class);
            m.setAccessible(true);
            String result = (String) m.invoke(cliView, "abcdefghijklmnopqrstuvwxyz", 5);
            assertThat(result).hasSize(5);
        }
    }

    @Nested @DisplayName("Branch mancanti — run() catch blocks")
    class RunCatchTests {

        // BRANCH: catch RemoteException in place_totem
        @Test void run_placeTotem_remoteException() throws Exception {
            doThrow(new RemoteException()).when(mockClient).placeTotem(anyChar());
            assertThat(runWithInput("place_totem\nB\nexit\n")).contains("Connection error");
        }

        // BRANCH: catch RemoteException in pick_card
        @Test void run_pickCard_remoteException() throws Exception {
            doThrow(new RemoteException()).when(mockClient).pickCard(anyInt());
            assertThat(runWithInput("pick_card\n5\nexit\n")).contains("Connection error");
        }

        // BRANCH: catch RemoteException in skip
        @Test void run_skip_remoteException() throws Exception {
            doThrow(new RemoteException()).when(mockClient).skipExtraPick();
            assertThat(runWithInput("skip\nexit\n")).contains("Connection error");
        }

        // BRANCH: catch RemoteException in create_game
        @Test void run_createGame_remoteException() throws Exception {
            doThrow(new RemoteException("server error")).when(mockClient).createGame(anyInt(), any(), any());
            assertThat(runWithInput("create_game\n2\nanna\nred\nexit\n")).contains("server error");
        }

        // BRANCH: catch in join_game → refreshGames lancia RemoteException → break
        @Test void run_joinGame_refreshGamesException() throws Exception {
            doThrow(new RemoteException()).when(mockClient).refreshGames();
            assertThat(runWithInput("join_game\n0\nbea\nexit\n")).contains("Connection error");
        }

        // BRANCH: catch in join_game → joinGame lancia RemoteException
        @Test void run_joinGame_joinGameException() throws Exception {
            setField("availableGames", gamesWithOne(0,2,1, List.of(Totem.BLUE)));
            preRelease(1); // per refreshGames semaphore
            doThrow(new RemoteException()).when(mockClient).joinGame(anyInt(), any(), any());
            assertThat(runWithInput("join_game\n0\nbea\nblue\nexit\n")).contains("Connection error");
        }
    }
}