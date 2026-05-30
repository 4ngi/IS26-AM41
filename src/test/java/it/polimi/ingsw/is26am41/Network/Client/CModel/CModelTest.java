/*package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.*;
import it.polimi.ingsw.is26am41.View.ModelObserver;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("CModel package — Test Suite Unificata")
class CModelTest {

    // ═══════════════════════════════════════════════════════════════════════
    // ClientPlayer
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientPlayer")
    class ClientPlayerTests {

        private ClientPlayer p;
        @BeforeEach void setUp() { p = new ClientPlayer("anna", Totem.RED); }

        @Test void constructor_foodAndPP_zero() {
            assertAll(() -> assertThat(p.getFood()).isZero(), () -> assertThat(p.getPP()).isZero());
        }
        @Test void constructor_nickname() { assertThat(p.getNickname()).isEqualTo("anna"); }
        @Test void constructor_totem()   { assertThat(p.getTotem()).isEqualTo(Totem.RED); }
        @Test void constructor_tribe_notNull() { assertThat(p.getTribe()).isNotNull(); }

        @Test void addFood_positive()        { p.addFood(5);           assertThat(p.getFood()).isEqualTo(5); }
        @Test void addFood_clampAtZero()     { p.addFood(3); p.addFood(-10); assertThat(p.getFood()).isZero(); }
        @Test void addFood_partialReduce()   { p.addFood(10); p.addFood(-3); assertThat(p.getFood()).isEqualTo(7); }
        @Test void addFood_zero_noChange()   { p.addFood(5); p.addFood(0); assertThat(p.getFood()).isEqualTo(5); }
        @Test void addFood_accumulates()     { p.addFood(3); p.addFood(2); assertThat(p.getFood()).isEqualTo(5); }

        @Test void addPP_positive()  { p.addPP(4);  assertThat(p.getPP()).isEqualTo(4); }
        @Test void addPP_negative()  { p.addPP(-3); assertThat(p.getPP()).isEqualTo(-3); }

        @Test void setFood_overrides() { p.addFood(10); p.setFood(3); assertThat(p.getFood()).isEqualTo(3); }
        @Test void setPP_overrides()   { p.addPP(10);  p.setPP(-5);  assertThat(p.getPP()).isEqualTo(-5); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientTribe
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientTribe")
    class ClientTribeTests {

        private ClientPlayer.ClientTribe t;
        @BeforeEach void setUp() { t = new ClientPlayer("x", Totem.BLUE).getTribe(); }

        @Test void initialState_allZero() {
            assertAll(
                    () -> assertThat(t.getTotCount()).isZero(),
                    () -> assertThat(t.getHunterCount()).isZero(),
                    () -> assertThat(t.getArtistCount()).isZero(),
                    () -> assertThat(t.getGathererCount()).isZero(),
                    () -> assertThat(t.getShamanCount()).isZero(),
                    () -> assertThat(t.getBuilderCount()).isZero(),
                    () -> assertThat(t.getInventorCount()).isZero(),
                    () -> assertThat(t.getShamanStars()).isZero(),
                    () -> assertThat(t.getBuildersDiscount()).isZero(),
                    () -> assertThat(t.getBuildersPP()).isZero(),
                    () -> assertThat(t.getDistinctInventorIconCount()).isZero(),
                    () -> assertThat(t.getBuildings()).isEmpty()
            );
        }

        @Test void incrementTotCount()     { t.incrementTotCount();     assertThat(t.getTotCount()).isEqualTo(1); }
        @Test void incrementHunterCount()  { t.incrementHunterCount();  assertThat(t.getHunterCount()).isEqualTo(1); }
        @Test void incrementArtistCount()  { t.incrementArtistCount();  assertThat(t.getArtistCount()).isEqualTo(1); }
        @Test void incrementGathererCount(){ t.incrementGathererCount();assertThat(t.getGathererCount()).isEqualTo(1); }
        @Test void incrementShamanCount()  { t.incrementShamanCount();  assertThat(t.getShamanCount()).isEqualTo(1); }
        @Test void incrementBuilderCount() { t.incrementBuilderCount(); assertThat(t.getBuilderCount()).isEqualTo(1); }

        @Test void addInventorIcon_iconCount()     { t.addInventorIcon(0); assertThat(t.getInventorIconCounts()[0]).isEqualTo(1); }
        @Test void addInventorIcon_inventorCount() { t.addInventorIcon(3); assertThat(t.getInventorCount()).isEqualTo(1); }
        @Test void addInventorIcon_sameIcon_twice() { t.addInventorIcon(2); t.addInventorIcon(2); assertThat(t.getInventorIconCounts()[2]).isEqualTo(2); }

        @Test void distinctIconCount_twoDistinct()    { t.addInventorIcon(0); t.addInventorIcon(1); assertThat(t.getDistinctInventorIconCount()).isEqualTo(2); }
        @Test void distinctIconCount_sameIcon_one()   { t.addInventorIcon(0); t.addInventorIcon(0); assertThat(t.getDistinctInventorIconCount()).isEqualTo(1); }
        @Test void distinctIconCount_noIcons_zero()   { assertThat(t.getDistinctInventorIconCount()).isZero(); }
        @Test void inventorIconCounts_length10()      { assertThat(t.getInventorIconCounts()).hasSize(10); }

        @Test void addShamanStars_accumulates()    { t.addShamanStars(2); t.addShamanStars(3); assertThat(t.getShamanStars()).isEqualTo(5); }
        @Test void addBuildersDiscount_accumulates(){ t.addBuildersDiscount(1); t.addBuildersDiscount(2); assertThat(t.getBuildersDiscount()).isEqualTo(3); }
        @Test void addBuildersPP_accumulates()     { t.addBuildersPP(3); t.addBuildersPP(4); assertThat(t.getBuildersPP()).isEqualTo(7); }

        @Test void addBuilding_appearsInList() {
            t.addBuilding(new ClientBuilding(96, Era.I, 4, 3, BuildingType.FoodBonusPerCharacterSet));
            assertThat(t.getBuildings()).hasSize(1);
        }
        @Test void getBuildings_defensiveCopy() {
            t.addBuilding(new ClientBuilding(96, Era.I, 4, 3, BuildingType.FoodBonusPerCharacterSet));
            t.getBuildings().clear();
            assertThat(t.getBuildings()).hasSize(1);
        }
        @Test void getBuildingsPP_sumsAll() {
            t.addBuilding(new ClientBuilding(96, Era.I, 4, 3, BuildingType.FoodBonusPerCharacterSet));
            t.addBuilding(new ClientBuilding(98, Era.I, 5, 2, BuildingType.ShamanicRitualLossProtection));
            assertThat(t.getBuildingsPP()).isEqualTo(5);
        }
        @Test void getBuildingsPP_empty_zero() { assertThat(t.getBuildingsPP()).isZero(); }

        @Test void getFinalPP_inventors_sameIcon() { t.addInventorIcon(0); t.addInventorIcon(0); assertThat(t.getFinalPP()).isEqualTo(2); }
        @Test void getFinalPP_artists_pair()       { t.incrementArtistCount(); t.incrementArtistCount(); assertThat(t.getFinalPP()).isEqualTo(10); }
        @Test void getFinalPP_artists_odd_roundDown(){ t.incrementArtistCount(); t.incrementArtistCount(); t.incrementArtistCount(); assertThat(t.getFinalPP()).isEqualTo(10); }
        @Test void getFinalPP_buildersPP()         { t.addBuildersPP(5); assertThat(t.getFinalPP()).isEqualTo(5); }
        @Test void getFinalPP_combined()           { t.addInventorIcon(0); t.addBuildersPP(3); assertThat(t.getFinalPP()).isEqualTo(4); }
        @Test void getFinalPP_allZero()            { assertThat(t.getFinalPP()).isZero(); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientArtist
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientArtist")
    class ClientArtistTests {
        @Test void addToTribe_incrementsTotAndArtist() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientArtist(10, Era.I, "ARTIST").addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getTotCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getArtistCount()).isEqualTo(1));
        }
        @Test void getCliDetails_empty() { assertThat(new ClientArtist(10, Era.I, "ARTIST").getCliDetails()).isEmpty(); }
        @Test void getters() {
            ClientArtist a = new ClientArtist(10, Era.I, "ARTIST");
            assertAll(() -> assertThat(a.getId()).isEqualTo(10),
                    () -> assertThat(a.getEra()).isEqualTo(Era.I),
                    () -> assertThat(a.getCharacterType()).isEqualTo("ARTIST"));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientGatherer
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientGatherer")
    class ClientGathererTests {
        @Test void addToTribe_incrementsTotAndGatherer() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientGatherer(5, Era.I, "GATHERER").addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getTotCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getGathererCount()).isEqualTo(1));
        }
        @Test void getCliDetails_empty() { assertThat(new ClientGatherer(5, Era.I, "GATHERER").getCliDetails()).isEmpty(); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientHunter
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientHunter")
    class ClientHunterTests {
        @Test void addToTribe_withHam_addsFood() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientHunter(1, Era.I, "HUNTER", true).addToTribe(p);
            assertThat(p.getFood()).isEqualTo(1);
        }
        @Test void addToTribe_withHam_twoHunters() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientHunter(1, Era.I, "HUNTER", true).addToTribe(p);
            new ClientHunter(2, Era.I, "HUNTER", true).addToTribe(p);
            assertThat(p.getFood()).isEqualTo(3);
        }
        @Test void addToTribe_noHam_noFood() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientHunter(0, Era.I, "HUNTER", false).addToTribe(p);
            assertThat(p.getFood()).isZero();
        }
        @Test void addToTribe_incrementsHunterCount() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientHunter(0, Era.I, "HUNTER", false).addToTribe(p);
            assertThat(p.getTribe().getHunterCount()).isEqualTo(1);
        }
        @Test void addToTribe_incrementsTotCount() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientHunter(0, Era.I, "HUNTER", false).addToTribe(p);
            assertThat(p.getTribe().getTotCount()).isEqualTo(1);
        }
        @Test void hasHam_true()  { assertThat(new ClientHunter(0, Era.I, "HUNTER", true).hasHam()).isTrue(); }
        @Test void hasHam_false() { assertThat(new ClientHunter(0, Era.I, "HUNTER", false).hasHam()).isFalse(); }
        @Test void getCliDetails_ham()   { assertThat(new ClientHunter(0, Era.I, "HUNTER", true).getCliDetails()).isEqualTo("ham"); }
        @Test void getCliDetails_noHam() { assertThat(new ClientHunter(0, Era.I, "HUNTER", false).getCliDetails()).isEmpty(); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientShaman
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientShaman")
    class ClientShamanTests {
        @Test void addToTribe_incrementsAll() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientShaman(4, Era.I, "SHAMAN", 2).addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getTotCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getShamanCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getShamanStars()).isEqualTo(2));
        }
        @Test void twoShamans_starsAccumulate() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientShaman(4, Era.I, "SHAMAN", 2).addToTribe(p);
            new ClientShaman(3, Era.I, "SHAMAN", 1).addToTribe(p);
            assertThat(p.getTribe().getShamanStars()).isEqualTo(3);
        }
        @Test void getCliDetails() { assertThat(new ClientShaman(4, Era.I, "SHAMAN", 3).getCliDetails()).isEqualTo("stars: 3"); }
        @Test void getStars()      { assertThat(new ClientShaman(4, Era.I, "SHAMAN", 2).getStars()).isEqualTo(2); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientInventor
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientInventor")
    class ClientInventorTests {
        @Test void addToTribe_incrementsTotAndIcon() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientInventor(13, Era.I, "INVENTOR", 0).addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getTotCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getInventorIconCounts()[0]).isEqualTo(1));
        }
        @Test void getCliDetails_containsIcon() {
            assertThat(new ClientInventor(13, Era.I, "INVENTOR", 0).getCliDetails()).contains("icon:");
        }
        @ParameterizedTest @ValueSource(ints = {0,1,2,3,4,5,6,7,8,9})
        void getCliDetails_allIconTypes(int iconType) {
            assertThatNoException().isThrownBy(() ->
                    new ClientInventor(13, Era.I, "INVENTOR", iconType).getCliDetails());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientBuilder
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientBuilder")
    class ClientBuilderTests {
        @Test void addToTribe_incrementsAll() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientBuilder(7, Era.I, "BUILDER", 1, 3).addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getTotCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getBuilderCount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getBuildersDiscount()).isEqualTo(1),
                    () -> assertThat(p.getTribe().getBuildersPP()).isEqualTo(3));
        }
        @Test void twoBuilders_accumulate() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED);
            new ClientBuilder(7, Era.I, "BUILDER", 1, 3).addToTribe(p);
            new ClientBuilder(8, Era.I, "BUILDER", 2, 2).addToTribe(p);
            assertAll(() -> assertThat(p.getTribe().getBuilderCount()).isEqualTo(2),
                    () -> assertThat(p.getTribe().getBuildersDiscount()).isEqualTo(3),
                    () -> assertThat(p.getTribe().getBuildersPP()).isEqualTo(5));
        }
        @Test void getCliDetails_format() {
            String d = new ClientBuilder(7, Era.I, "BUILDER", 1, 3).getCliDetails();
            assertAll(() -> assertThat(d).contains("disc:1"),
                    () -> assertThat(d).contains("endGamePP:3"),
                    () -> assertThat(d).contains("\n"));
        }
        @Test void getDiscount()  { assertThat(new ClientBuilder(7,Era.I,"BUILDER",2,0).getDiscount()).isEqualTo(2); }
        @Test void getEndGamePP() { assertThat(new ClientBuilder(7,Era.I,"BUILDER",0,5).getEndGamePP()).isEqualTo(5); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientBuilding
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientBuilding")
    class ClientBuildingTests {

        private ClientBuilding b;
        @BeforeEach void setUp() { b = new ClientBuilding(96, Era.I, 4, 3, BuildingType.FoodBonusPerCharacterSet); }

        @Test void addToTribe_foodSufficient_deductsFood() throws PickCardException {
            ClientPlayer p = new ClientPlayer("a", Totem.RED); p.addFood(10);
            b.addToTribe(p);
            assertThat(p.getFood()).isEqualTo(6);
        }
        @Test void addToTribe_foodSufficient_addsBuilding() throws PickCardException {
            ClientPlayer p = new ClientPlayer("a", Totem.RED); p.addFood(10);
            b.addToTribe(p);
            assertThat(p.getTribe().getBuildings()).hasSize(1);
        }
        @Test void addToTribe_withDiscount_deductsLess() throws PickCardException {
            ClientPlayer p = new ClientPlayer("a", Totem.RED); p.addFood(10);
            p.getTribe().addBuildersDiscount(2); // cost=4-2=2
            b.addToTribe(p);
            assertThat(p.getFood()).isEqualTo(8);
        }
        @Test void addToTribe_discountExceedsCost_paysZero() throws PickCardException {
            ClientPlayer p = new ClientPlayer("a", Totem.RED); p.addFood(5);
            p.getTribe().addBuildersDiscount(10); // 10 > 4 → pays 0
            b.addToTribe(p);
            assertThat(p.getFood()).isEqualTo(5);
        }
        @Test void addToTribe_foodInsufficient_throws() {
            ClientPlayer p = new ClientPlayer("a", Totem.RED); p.addFood(2);
            assertThatThrownBy(() -> b.addToTribe(p))
                    .isInstanceOf(PickCardException.class)
                    .hasMessageContaining("cannot afford");
        }
        @Test void getCliDetails_notNull() { assertThat(b.getCliDetails()).isNotNull(); }
        @Test void getters() {
            assertAll(() -> assertThat(b.getId()).isEqualTo(96),
                    () -> assertThat(b.getEra()).isEqualTo(Era.I),
                    () -> assertThat(b.getFoodCost()).isEqualTo(4),
                    () -> assertThat(b.getPP()).isEqualTo(3));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientCardRow
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientCardRow")
    class ClientCardRowTests {

        private ClientCardRow row;
        @BeforeEach void setUp() { row = new ClientCardRow(); }

        @Test void constructor_allEmpty() {
            assertAll(() -> assertThat(row.getCharacters()).isEmpty(),
                    () -> assertThat(row.getBuildings()).isEmpty(),
                    () -> assertThat(row.getEvents()).isEmpty(),
                    () -> assertThat(row.getSustenances()).isEmpty());
        }
        @Test void isUpperRow_defaultFalse() { assertThat(row.isUpperRow()).isFalse(); }
        @Test void isEmpty_true()            { assertThat(row.isEmpty()).isTrue(); }
        @Test void isEmpty_false_character() { row.addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false)); assertThat(row.isEmpty()).isFalse(); }
        @Test void isEmpty_false_building()  { row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet)); assertThat(row.isEmpty()).isFalse(); }
        @Test void isEmpty_false_characterEmpty_buildingNotEmpty() {
            // BRANCH: characters.isEmpty()=true MA buildings.isEmpty()=false
            row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet));
            assertThat(row.isEmpty()).isFalse();
        }

        @Test void addCharacterCard()  { row.addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false)); assertThat(row.getCharacters()).hasSize(1); }
        @Test void addEventCard()      { row.addEventCard(new ClientCardRow.ClientEventRow(84,Era.I,false,"Hunt",1,0,-1)); assertThat(row.getEvents()).hasSize(1); }
        @Test void addSustenanceCard() { row.addSustenanceCard(new ClientCardRow.ClientEventRow(87,Era.I,false,"Sust",0,-1,-1)); assertThat(row.getSustenances()).hasSize(1); }
        @Test void addBuildingCard()   { row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet)); assertThat(row.getBuildings()).hasSize(1); }

        @Test void removeCardById_character() { row.addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false)); row.removeCardById(0); assertThat(row.getCharacters()).isEmpty(); }
        @Test void removeCardById_building()  { row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet)); row.removeCardById(96); assertThat(row.getBuildings()).isEmpty(); }
        @Test void removeCardById_onlyMatching() {
            row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet));
            row.addBuildingCard(new ClientBuilding(98,Era.I,5,2,BuildingType.ShamanicRitualLossProtection));
            row.removeCardById(96);
            assertThat(row.getBuildings()).hasSize(1);
            assertThat(row.getBuildings().get(0).getId()).isEqualTo(98);
        }
        @Test void removeCardById_nonExistent_noChange() {
            row.addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false));
            row.removeCardById(999);
            assertThat(row.getCharacters()).hasSize(1);
        }
        @Test void clear_emptiesAll() {
            row.addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false));
            row.addBuildingCard(new ClientBuilding(96,Era.I,4,3,BuildingType.FoodBonusPerCharacterSet));
            row.addEventCard(new ClientCardRow.ClientEventRow(84,Era.I,false,"Hunt",1,0,-1));
            row.addSustenanceCard(new ClientCardRow.ClientEventRow(87,Era.I,false,"Sust",0,-1,-1));
            row.clear();
            assertAll(() -> assertThat(row.getCharacters()).isEmpty(),
                    () -> assertThat(row.getBuildings()).isEmpty(),
                    () -> assertThat(row.getEvents()).isEmpty(),
                    () -> assertThat(row.getSustenances()).isEmpty());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientCardRow.ClientEventRow
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientEventRow")
    class ClientEventRowTests {
        @Test void getCliDetails_ppWinner()    { assertThat(new ClientCardRow.ClientEventRow(84,Era.I,false,"Hunt",1,0,-1).getCliDetails()).contains("pp+:1"); }
        @Test void getCliDetails_ppLoser()     { assertThat(new ClientCardRow.ClientEventRow(87,Era.I,false,"Sust",0,-1,-1).getCliDetails()).contains("pp-:-1"); }
        @Test void getCliDetails_minArtists()  { assertThat(new ClientCardRow.ClientEventRow(86,Era.I,false,"Cave",1,-2,1).getCliDetails()).contains("\n").contains("minArtists"); }
        @Test void getCliDetails_allZero_empty(){ assertThat(new ClientCardRow.ClientEventRow(99,Era.I,false,"X",0,0,-1).getCliDetails()).isEmpty(); }
        @Test void getCliDetails_both()        {
            String d = new ClientCardRow.ClientEventRow(86,Era.I,false,"Cave",1,-2,-1).getCliDetails();
            assertAll(() -> assertThat(d).contains("pp+:1"), () -> assertThat(d).contains("pp-:-2"));
        }
        @Test void getCliDetails_minArtistsZero_noNewline() {
            assertThat(new ClientCardRow.ClientEventRow(84,Era.I,false,"Hunt",1,0,0).getCliDetails()).doesNotContain("\n");
        }
        @Test void getters() {
            ClientCardRow.ClientEventRow e = new ClientCardRow.ClientEventRow(84,Era.I,true,"Hunt",1,-1,2);
            assertAll(() -> assertThat(e.getId()).isEqualTo(84),
                    () -> assertThat(e.getEra()).isEqualTo(Era.I),
                    () -> assertThat(e.isFinal()).isTrue(),
                    () -> assertThat(e.getEventType()).isEqualTo("Hunt"),
                    () -> assertThat(e.getPPWinner()).isEqualTo(1),
                    () -> assertThat(e.getPPLoser()).isEqualTo(-1),
                    () -> assertThat(e.getMinArtistsToWin()).isEqualTo(2));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientOfferTile
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientOfferTile")
    class ClientOfferTileTests {

        private ClientOfferTile tile;
        @BeforeEach void setUp() { tile = new ClientOfferTile('B', false, 1, 2); }

        @Test void constructor_notBusy()    { assertThat(tile.isBusy()).isFalse(); }
        @Test void constructor_playerNull() { assertThat(tile.getPlayer()).isNull(); }
        @Test void getters() {
            assertAll(() -> assertThat(tile.getId()).isEqualTo('B'),
                    () -> assertThat(tile.isHam()).isFalse(),
                    () -> assertThat(tile.getNumUpArrows()).isEqualTo(1),
                    () -> assertThat(tile.getNumDownArrows()).isEqualTo(2));
        }
        @Test void hamTile_isHamTrue() { assertThat(new ClientOfferTile('A',true,0,0).isHam()).isTrue(); }

        @Test void setPlayer_makesBusy()       { tile.setPlayer(new ClientPlayer("a",Totem.RED)); assertThat(tile.isBusy()).isTrue(); }
        @Test void setPlayer_setsRemainingPicks() {
            tile.setPlayer(new ClientPlayer("a",Totem.RED));
            assertAll(() -> assertThat(tile.getRemainingPicks(true)).isEqualTo(1),
                    () -> assertThat(tile.getRemainingPicks(false)).isEqualTo(2));
        }
        @Test void clearOfferTile_notBusy()   { tile.setPlayer(new ClientPlayer("a",Totem.RED)); tile.clearOfferTile(); assertThat(tile.isBusy()).isFalse(); }
        @Test void clearOfferTile_playerNull() { tile.setPlayer(new ClientPlayer("a",Totem.RED)); tile.clearOfferTile(); assertThat(tile.getPlayer()).isNull(); }

        @Test void setRemainingPicks_upper() { tile.setRemainingPicks(true,5);  assertThat(tile.getRemainingPicks(true)).isEqualTo(5); }
        @Test void setRemainingPicks_lower() { tile.setRemainingPicks(false,3); assertThat(tile.getRemainingPicks(false)).isEqualTo(3); }

        @Test void copy_isNewObject()     { assertThat(tile.copy()).isNotSameAs(tile); }
        @Test void copy_notBusy()         { tile.setPlayer(new ClientPlayer("a",Totem.RED)); assertThat(tile.copy().isBusy()).isFalse(); }
        @Test void copy_sameProperties()  {
            ClientOfferTile c = tile.copy();
            assertAll(() -> assertThat(c.getId()).isEqualTo('B'),
                    () -> assertThat(c.isHam()).isFalse(),
                    () -> assertThat(c.getNumUpArrows()).isEqualTo(1),
                    () -> assertThat(c.getNumDownArrows()).isEqualTo(2));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientTurnOrderSlot
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientTurnOrderSlot")
    class ClientTurnOrderSlotTests {

        private ClientTurnOrderSlot slot;
        @BeforeEach void setUp() { slot = new ClientTurnOrderSlot(1,2,-1); }

        @Test void constructor_notBusy()    { assertThat(slot.isBusy()).isFalse(); }
        @Test void constructor_playerNull() { assertThat(slot.getPlayer()).isNull(); }
        @Test void getters() {
            assertAll(() -> assertThat(slot.getPosition()).isEqualTo(1),
                    () -> assertThat(slot.getFood()).isEqualTo(2),
                    () -> assertThat(slot.getPP()).isEqualTo(-1));
        }
        @Test void setPlayer_makesBusy()   { slot.setPlayer(new ClientPlayer("a",Totem.RED)); assertThat(slot.isBusy()).isTrue(); }
        @Test void setPlayer_storesPlayer(){ ClientPlayer p = new ClientPlayer("a",Totem.RED); slot.setPlayer(p); assertThat(slot.getPlayer()).isSameAs(p); }
        @Test void clearOrderSlot_notBusy(){ slot.setPlayer(new ClientPlayer("a",Totem.RED)); slot.clearOrderSlot(); assertThat(slot.isBusy()).isFalse(); }
        @Test void clearOrderSlot_playerNull(){ slot.setPlayer(new ClientPlayer("a",Totem.RED)); slot.clearOrderSlot(); assertThat(slot.getPlayer()).isNull(); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientTurnOrderTile
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientTurnOrderTile")
    class ClientTurnOrderTileTests {

        private ClientTurnOrderTile tile;
        @BeforeEach void setUp() {
            tile = new ClientTurnOrderTile(2, List.of(
                    new ClientTurnOrderSlot(1,1,0),
                    new ClientTurnOrderSlot(2,-1,-2)));
        }

        @Test void getSlot_first()  { assertThat(tile.getSlot(0).getPosition()).isEqualTo(1); }
        @Test void getSlot_second() { assertThat(tile.getSlot(1).getFood()).isEqualTo(-1); }
        @Test void getSlots_unmodifiable() {
            assertThatThrownBy(() -> tile.getSlots().clear()).isInstanceOf(UnsupportedOperationException.class);
        }
        @Test void setInFirstFreeSlot_first()  { tile.setInFirstFreeSlot(new ClientPlayer("a",Totem.RED)); assertThat(tile.getSlot(0).isBusy()).isTrue(); }
        @Test void setInFirstFreeSlot_second() {
            tile.setInFirstFreeSlot(new ClientPlayer("a",Totem.RED));
            tile.setInFirstFreeSlot(new ClientPlayer("b",Totem.BLUE));
            assertThat(tile.getSlot(1).isBusy()).isTrue();
        }
        @Test void setInFirstFreeSlot_allBusy_noException() {
            tile.setInFirstFreeSlot(new ClientPlayer("a",Totem.RED));
            tile.setInFirstFreeSlot(new ClientPlayer("b",Totem.BLUE));
            assertThatNoException().isThrownBy(() -> tile.setInFirstFreeSlot(new ClientPlayer("c",Totem.YELLOW)));
        }
        @Test void copy_isNewObject()       { assertThat(tile.copy()).isNotSameAs(tile); }
        @Test void copy_slotsNotBusy()      { tile.setInFirstFreeSlot(new ClientPlayer("a",Totem.RED)); assertThat(tile.copy().getSlot(0).isBusy()).isFalse(); }
        @Test void copy_sameSlotCount()     { assertThat(tile.copy().getSlots()).hasSize(2); }
        @Test void copy_sameSlotProperties(){
            ClientTurnOrderTile c = tile.copy();
            assertAll(() -> assertThat(c.getSlot(0).getFood()).isEqualTo(1),
                    () -> assertThat(c.getSlot(1).getPP()).isEqualTo(-2));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientCardRepo
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientCardRepo")
    class ClientCardRepoTests {
        @Test void getBuilding_valid()   { assertThat(ClientCardRepo.getBuilding(96)).isNotNull(); }
        @Test void getBuilding_invalid() { assertThatThrownBy(() -> ClientCardRepo.getBuilding(-1)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Building not found"); }
        @Test void getCharacter_valid()  { assertThat(ClientCardRepo.getCharacter(0)).isNotNull(); }
        @Test void getCharacter_invalid(){ assertThatThrownBy(() -> ClientCardRepo.getCharacter(-999)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Character not found"); }
        @Test void getEvent_valid()      { assertThat(ClientCardRepo.getEvent(84)).isNotNull(); }
        @Test void getEvent_invalid()    { assertThatThrownBy(() -> ClientCardRepo.getEvent(-1)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Event not found"); }
        @Test void getOfferTile_valid()  { assertThat(ClientCardRepo.getOfferTile('B')).isNotNull(); }
        @Test void getOfferTile_isCopy() { assertThat(ClientCardRepo.getOfferTile('B').isBusy()).isFalse(); }
        @Test void getTurnOrderTile_2()  { assertThat(ClientCardRepo.getTurnOrderTile(2)).isNotNull(); }
        @Test void getTurnOrderTile_isCopy() { assertThat(ClientCardRepo.getTurnOrderTile(2).getSlots()).allMatch(s -> !s.isBusy()); }
        @Test void getCharacter_hunter()   { assertThat(ClientCardRepo.getCharacter(0)).isInstanceOf(ClientHunter.class); }
        @Test void getCharacter_shaman()   { assertThat(ClientCardRepo.getCharacter(3)).isInstanceOf(ClientShaman.class); }
        @Test void getCharacter_builder()  { assertThat(ClientCardRepo.getCharacter(7)).isInstanceOf(ClientBuilder.class); }
        @Test void getCharacter_artist()   { assertThat(ClientCardRepo.getCharacter(10)).isInstanceOf(ClientArtist.class); }
        @Test void getCharacter_gatherer() { assertThat(ClientCardRepo.getCharacter(5)).isInstanceOf(ClientGatherer.class); }
        @Test void getCharacter_inventor() { assertThat(ClientCardRepo.getCharacter(13)).isInstanceOf(ClientInventor.class); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // GameInfo
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("GameInfo")
    class GameInfoTests {
        @Test void getters() {
            GameInfo gi = new GameInfo(0,2,1, List.of(Totem.BLUE,Totem.RED));
            assertAll(() -> assertThat(gi.gameId()).isZero(),
                    () -> assertThat(gi.finalPlayers()).isEqualTo(2),
                    () -> assertThat(gi.currentPlayers()).isEqualTo(1),
                    () -> assertThat(gi.availableTotems()).containsExactly(Totem.BLUE,Totem.RED));
        }
        @Test void emptyTotems_valid()   { assertThatNoException().isThrownBy(() -> new GameInfo(1,3,2,List.of())); }
        @Test void equality_sameValues() { assertThat(new GameInfo(0,2,1,List.of())).isEqualTo(new GameInfo(0,2,1,List.of())); }
        @Test void toString_notNull()    { assertThat(new GameInfo(0,2,1,List.of()).toString()).isNotNull(); }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ClientModel
    // ═══════════════════════════════════════════════════════════════════════

    @Nested @DisplayName("ClientModel")
    class ClientModelTests {

        private ClientModel model;
        private ModelObserver mockObserver;

        @BeforeEach void setUp() {
            model = new ClientModel();
            mockObserver = mock(ModelObserver.class);
            model.registerObserver(mockObserver);
        }

        // ── Helpers ────────────────────────────────────────────────────────

        private void injectPlayers(ClientPlayer... players) throws Exception {
            Field f = ClientModel.class.getDeclaredField("players");
            f.setAccessible(true);
            ArrayList<ClientPlayer> list = (ArrayList<ClientPlayer>) f.get(model);
            list.clear(); list.addAll(Arrays.asList(players));
        }
        private void injectTurnOrderTile(ClientTurnOrderTile tile) throws Exception {
            Field f = ClientModel.class.getDeclaredField("turnOrderTile");
            f.setAccessible(true); f.set(model, tile);
        }
        private void injectOfferTile(ClientOfferTile tile) throws Exception {
            Field f = ClientModel.class.getDeclaredField("offerTrack");
            f.setAccessible(true);
            ((ArrayList<ClientOfferTile>) f.get(model)).add(tile);
        }
        private void injectCurrentPlayer(ClientPlayer p) throws Exception {
            Field f = ClientModel.class.getDeclaredField("currentPlayer");
            f.setAccessible(true); f.set(model, p);
        }
        private ClientTurnOrderTile makeTile(int n) {
            List<ClientTurnOrderSlot> slots = new ArrayList<>();
            for (int i = 0; i < n; i++) slots.add(new ClientTurnOrderSlot(i+1,1,0));
            return new ClientTurnOrderTile(n, slots);
        }
        private ClientPlayer setupFull(String nick, Totem totem, char letter) throws Exception {
            ClientPlayer p = new ClientPlayer(nick, totem);
            injectPlayers(p); injectTurnOrderTile(makeTile(2));
            ClientOfferTile tile = new ClientOfferTile(letter, false, 1, 1);
            tile.setPlayer(p); injectOfferTile(tile); injectCurrentPlayer(p);
            return p;
        }

        // ── Costruttore ────────────────────────────────────────────────────

        @Test void initialState() {
            assertAll(() -> assertThat(model.getNumPlayers()).isZero(),
                    () -> assertThat(model.getCurrentRound()).isZero(),
                    () -> assertThat(model.getCurrentEra()).isNull(),
                    () -> assertThat(model.getPlayers()).isEmpty(),
                    () -> assertThat(model.getOfferTrack()).isEmpty(),
                    () -> assertThat(model.getTurnOrderTile()).isNull(),
                    () -> assertThat(model.getCurrentPlayer()).isNull());
        }
        @Test void getCardRow_upper_notNull()              { assertThat(model.getCardRow(true)).isNotNull(); }
        @Test void getCardRow_lower_notNull()              { assertThat(model.getCardRow(false)).isNotNull(); }
        @Test void getCardRow_upper_differentFromLower()   { assertThat(model.getCardRow(true)).isNotSameAs(model.getCardRow(false)); }

        // ── getTileByPlayer ────────────────────────────────────────────────

        @Test void getTileByPlayer_found() throws Exception {
            ClientPlayer p = new ClientPlayer("anna",Totem.RED); injectPlayers(p);
            ClientOfferTile tile = new ClientOfferTile('B',false,1,1); tile.setPlayer(p); injectOfferTile(tile);
            assertThat(model.getTileByPlayer(p)).isSameAs(tile);
        }
        @Test void getTileByPlayer_notFound_throws() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            assertThatThrownBy(() -> model.getTileByPlayer(new ClientPlayer("anna",Totem.RED)))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("No tile found");
        }
        @Test void getTileByPlayer_tileBusyDifferentPlayer_throws() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED);
            ClientPlayer bea  = new ClientPlayer("bea",Totem.BLUE);
            injectPlayers(anna,bea);
            ClientOfferTile tile = new ClientOfferTile('B',false,1,1); tile.setPlayer(bea); injectOfferTile(tile);
            assertThatThrownBy(() -> model.getTileByPlayer(anna)).isInstanceOf(IllegalArgumentException.class);
        }

        // ── getCurrentPlayerByNickname ─────────────────────────────────────

        @Test void getCurrentPlayerByNickname() throws Exception {
            injectCurrentPlayer(new ClientPlayer("anna",Totem.RED));
            assertThat(model.getCurrentPlayerByNickname()).isEqualTo("anna");
        }

        // ── getPlayerByNickname (private) ──────────────────────────────────

        @Test void getPlayerByNickname_notFound_throws() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            assertThatThrownBy(() -> model.visit(new TurnChangedEvent("bea","pick card")))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Player not found");
        }

        // ── visit(GameCreatedEvent) ────────────────────────────────────────

        @Test void gameCreated_callsShowDelta() {
            model.visit(new GameCreatedEvent(0,"anna",Totem.RED,2));
            verify(mockObserver).showDelta(isA(GameCreatedEvent.class));
        }

        // ── visit(GameStartedEvent) ────────────────────────────────────────

        private GameStartedEvent startEvent(List<String> nicks, List<Totem> totems,
                                            Map<String,Integer> food, List<Character> tiles,
                                            List<Integer> upper, List<Integer> lower,
                                            List<Integer> buildings, List<Integer> events,
                                            List<Integer> sust, Era era, int round) {
            return new GameStartedEvent(nicks,totems,food,tiles,upper,lower,buildings,events,sust,era,round);
        }

        @Test void gameStarted_setsNumPlayers() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED,Totem.BLUE),Map.of("anna",2,"bea",3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0));
            assertThat(model.getNumPlayers()).isEqualTo(2);
        }
        @Test void gameStarted_setsEra() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.BLUE),Map.of("anna",2, "bea", 3),List.of('B', 'C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.II,0));
            assertThat(model.getCurrentEra()).isEqualTo(Era.II);
        }
        @Test void gameStarted_setsRound() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B', 'C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,3));
            assertThat(model.getCurrentRound()).isEqualTo(3);
        }
        @Test void gameStarted_addsPlayers() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED,Totem.BLUE),Map.of("anna",2,"bea",3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0));
            assertThat(model.getPlayers()).hasSize(2);
        }
        @Test void gameStarted_setsInitialFood() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.BLUE),Map.of("anna",5, "bea", 3),List.of('B', 'C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0));
            assertThat(model.getPlayers().get(0).getFood()).isEqualTo(5);
        }
        @Test void gameStarted_buildsOfferTrack() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED,Totem.PURPLE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0));
            assertThat(model.getOfferTrack()).hasSize(2);
        }
        @Test void gameStarted_setsCurrentPlayer() {
            model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.PURPLE),Map.of("anna",2, "bea", 3),List.of('B', 'C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0));
            assertThat(model.getCurrentPlayer().getNickname()).isEqualTo("anna");
        }
        @Test void gameStarted_withCharCards()   { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(5),List.of(),List.of(),List.of(),List.of(),Era.I,0)); assertThat(model.getCardRow(true).getCharacters()).hasSize(1); }
        @Test void gameStarted_withBuildings()   { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(96),List.of(),List.of(),Era.I,0)); assertThat(model.getCardRow(true).getBuildings()).hasSize(1); }
        @Test void gameStarted_withEvents()      { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(84),List.of(),Era.I,0)); assertThat(model.getCardRow(true).getEvents()).hasSize(1); }
        @Test void gameStarted_withSustenances() { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(87),Era.I,0)); assertThat(model.getCardRow(true).getSustenances()).hasSize(1); }
        @Test void gameStarted_withLowerRow()    { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(5),List.of(),List.of(),List.of(),Era.I,0)); assertThat(model.getCardRow(false).getCharacters()).hasSize(1); }
        @Test void gameStarted_callsShowDelta()  { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0)); verify(mockObserver).showDelta(isA(GameStartedEvent.class)); }
        @Test void gameStarted_callsShowBoard()  { model.visit(startEvent(List.of("anna","bea"),List.of(Totem.RED, Totem.WHITE),Map.of("anna",2, "bea", 3),List.of('B','C'),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,0)); verify(mockObserver).showBoard(any(),any(),any(),any(),any(),anyInt(),any(),any()); }

        // ── visit(PlayerJoinedEvent) ───────────────────────────────────────

        @Test void playerJoined_callsShowDelta() {
            model.visit(new PlayerJoinedEvent("bea",Totem.BLUE,1));
            verify(mockObserver).showDelta(isA(PlayerJoinedEvent.class));
        }

        // ── visit(TotemPlacedEvent) ────────────────────────────────────────

        @Test void totemPlaced_clearedSlotNull_doesNotClearSlot() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            injectTurnOrderTile(makeTile(2)); model.getTurnOrderTile().getSlot(0).setPlayer(anna);
            injectOfferTile(new ClientOfferTile('B',false,1,0));
            model.visit(new TotemPlacedEvent("anna",null,new TileBusyDTO('B',"anna")));
            assertThat(model.getTurnOrderTile().getSlot(0).isBusy()).isTrue();
        }
        @Test void totemPlaced_clearedSlotNotNull_clearsSlot() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            injectTurnOrderTile(makeTile(2)); model.getTurnOrderTile().getSlot(0).setPlayer(anna);
            injectOfferTile(new ClientOfferTile('B',false,1,0));
            model.visit(new TotemPlacedEvent("anna",new SlotClearedDTO("anna",1),new TileBusyDTO('B',"anna")));
            assertThat(model.getTurnOrderTile().getSlot(0).isBusy()).isFalse();
        }
        @Test void totemPlaced_occupiesOfferTile() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            injectTurnOrderTile(makeTile(2));
            ClientOfferTile offer = new ClientOfferTile('C',false,1,0); injectOfferTile(offer);
            model.visit(new TotemPlacedEvent("anna",null,new TileBusyDTO('C',"anna")));
            assertThat(offer.isBusy()).isTrue();
        }
        @Test void totemPlaced_callsShowDelta() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            injectTurnOrderTile(makeTile(2)); injectOfferTile(new ClientOfferTile('B',false,1,0));
            model.visit(new TotemPlacedEvent("anna",null,new TileBusyDTO('B',"anna")));
            verify(mockObserver).showDelta(isA(TotemPlacedEvent.class));
        }

        // ── visit(FoodBonusPickedEvent) ────────────────────────────────────

        private FoodBonusPickedEvent foodBonusEvent(String nick, int food, char letter, int slot, int foodAfter, int ppAfter) {
            return new FoodBonusPickedEvent(nick, food, new TileFreedDTO(letter), new SlotSetDTO(nick,slot,foodAfter,ppAfter,0,0));
        }
        private void setupFoodBonus(ClientPlayer p, char letter) throws Exception {
            injectPlayers(p); injectTurnOrderTile(makeTile(2));
            ClientOfferTile offer = new ClientOfferTile(letter,true,0,0); offer.setPlayer(p); injectOfferTile(offer);
        }

        @Test void foodBonus_addsFood() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); setupFoodBonus(anna,'A');
            model.visit(foodBonusEvent("anna",3,'A',1,5,0));
            assertThat(anna.getFood()).isEqualTo(5);
        }
        @Test void foodBonus_clearsTile() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); setupFoodBonus(anna,'A');
            ClientOfferTile offer = model.getOfferTrack().get(0);
            model.visit(foodBonusEvent("anna",3,'A',1,5,0));
            assertThat(offer.isBusy()).isFalse();
        }
        @Test void foodBonus_setsSlot() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); setupFoodBonus(anna,'A');
            model.visit(foodBonusEvent("anna",3,'A',0,5,0));
            assertThat(model.getTurnOrderTile().getSlot(0).isBusy()).isTrue();
        }
        @Test void foodBonus_updatesPP() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); setupFoodBonus(anna,'A');
            model.visit(new FoodBonusPickedEvent("anna",3,new TileFreedDTO('A'),new SlotSetDTO("anna",0,5,7,0,7)));
            assertThat(anna.getPP()).isEqualTo(7);
        }
        @Test void foodBonus_callsShowDelta() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); setupFoodBonus(anna,'A');
            model.visit(foodBonusEvent("anna",3,'A',1,5,0));
            verify(mockObserver).showDelta(isA(FoodBonusPickedEvent.class));
        }

        // ── visit(CardPickedEvent) ─────────────────────────────────────────

        @Test void cardPicked_building_addsToTribe() throws Exception {
            ClientPlayer anna = setupFull("anna",Totem.RED,'B');
            model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(96),5,0,0,0,true));
            assertThat(anna.getTribe().getBuildings()).hasSize(1);
        }
        @Test void cardPicked_character_addsToTribe() throws Exception {
            ClientPlayer anna = setupFull("anna",Totem.RED,'B');
            model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(5),5,0,0,0,true));
            assertThat(anna.getTribe().getGathererCount()).isEqualTo(1);
        }
        @Test void cardPicked_above114_noBranch() throws Exception {
            setupFull("anna",Totem.RED,'B');
            assertThatNoException().isThrownBy(() ->
                    model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(200),5,0,0,0,true)));
        }
        @Test void cardPicked_removesFromUpperRow() throws Exception {
            setupFull("anna",Totem.RED,'B');
            model.getCardRow(true).addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false));
            model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(0),5,0,0,0,true));
            assertThat(model.getCardRow(true).getCharacters()).isEmpty();
        }
        @Test void cardPicked_removesFromLowerRow() throws Exception {
            setupFull("anna",Totem.RED,'B');
            model.getCardRow(false).addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false));
            model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(0),5,0,0,0,false));
            assertThat(model.getCardRow(false).getCharacters()).isEmpty();
        }
        @Test void cardPicked_callsShowDelta() throws Exception {
            setupFull("anna",Totem.RED,'B');
            model.visit(new CardPickedEvent("anna",new CardAcquiredDTO(200),5,0,0,0,true));
            verify(mockObserver).showDelta(isA(CardPickedEvent.class));
        }

        // ── visit(TurnChangedEvent) ────────────────────────────────────────

        @Test void turnChanged_updatesCurrentPlayer() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED), new ClientPlayer("bea",Totem.BLUE));
            model.visit(new TurnChangedEvent("bea","pick card"));
            assertThat(model.getCurrentPlayer().getNickname()).isEqualTo("bea");
        }
        @Test void turnChanged_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new TurnChangedEvent("anna","place totem"));
            verify(mockObserver).showDelta(isA(TurnChangedEvent.class));
        }

        // ── visit(GameEndedEvent) ──────────────────────────────────────────

        @Test void gameEnded_updatesPP_notNull() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new GameEndedEvent(0,Map.of("anna",15),Map.of("anna",3)));
            assertThat(anna.getPP()).isEqualTo(15);
        }
        @Test void gameEnded_ppNull_noUpdate() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED);
            ClientPlayer bea  = new ClientPlayer("bea",Totem.BLUE);
            injectPlayers(anna,bea);
            model.visit(new GameEndedEvent(0,Map.of("anna",10),Map.of("anna",2,"bea",1)));
            assertThat(bea.getPP()).isZero(); // BRANCH: pp == null
        }
        @Test void gameEnded_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new GameEndedEvent(0,Map.of("anna",5),Map.of("anna",2)));
            verify(mockObserver).showDelta(isA(GameEndedEvent.class));
        }

        // ── visit(EndOfTurnEvent) ──────────────────────────────────────────

        @Test void endOfTurn_clearsTile() throws Exception {
            ClientPlayer anna = setupFull("anna",Totem.RED,'B');
            ClientOfferTile tile = model.getOfferTrack().get(0);
            model.visit(new EndOfTurnEvent(new SlotSetDTO("anna",1,3,0,1,0),new TileFreedDTO('B'),false));
            assertThat(tile.isBusy()).isFalse();
        }
        @Test void endOfTurn_setsSlot() throws Exception {
            setupFull("anna",Totem.RED,'B');
            model.visit(new EndOfTurnEvent(new SlotSetDTO("anna",1,3,0,1,0),new TileFreedDTO('B'),false));
            assertThat(model.getTurnOrderTile().getSlot(0).isBusy()).isTrue();
        }
        @Test void endOfTurn_updatesFoodAfter() throws Exception {
            ClientPlayer anna = setupFull("anna",Totem.RED,'B');
            model.visit(new EndOfTurnEvent(new SlotSetDTO("anna",1,7,0,0,0),new TileFreedDTO('B'),false));
            assertThat(anna.getFood()).isEqualTo(7);
        }
        @Test void endOfTurn_updatesPPAfter() throws Exception {
            ClientPlayer anna = setupFull("anna",Totem.RED,'B');
            model.visit(new EndOfTurnEvent(new SlotSetDTO("anna",1,3,-2,0,-2),new TileFreedDTO('B'),false));
            assertThat(anna.getPP()).isEqualTo(-2);
        }
        @Test void endOfTurn_callsShowDelta() throws Exception {
            setupFull("anna",Totem.RED,'B');
            model.visit(new EndOfTurnEvent(new SlotSetDTO("anna",1,3,0,1,0),new TileFreedDTO('B'),false));
            verify(mockObserver).showDelta(isA(EndOfTurnEvent.class));
        }

        // ── visit(RowsUpdatedEvent) ────────────────────────────────────────

        private RowsUpdatedEvent rowsEvent(List<Integer> uc, List<Integer> ub, List<Integer> ue, List<Integer> us,
                                           List<Integer> lc, List<Integer> lb, List<Integer> le, List<Integer> ls,
                                           Era era, int round) {
            return new RowsUpdatedEvent(new RowDTO(uc, ue, us, ub), new RowDTO(lc, le, ls, lb), era, round);
        }
        private void setupForRows() throws Exception {
            injectCurrentPlayer(new ClientPlayer("x",Totem.RED));
            injectTurnOrderTile(makeTile(2));
        }

        @Test void rowsUpdated_updatesEra() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.II,2)); assertThat(model.getCurrentEra()).isEqualTo(Era.II); }
        @Test void rowsUpdated_updatesRound() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,5)); assertThat(model.getCurrentRound()).isEqualTo(5); }
        @Test void rowsUpdated_upperChars() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(5),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(true).getCharacters()).hasSize(1); }
        @Test void rowsUpdated_upperBuildings() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(96),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(true).getBuildings()).hasSize(1); }
        @Test void rowsUpdated_upperEvents() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(84),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(true).getEvents()).hasSize(1); }
        @Test void rowsUpdated_upperSust() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(87),List.of(),List.of(),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(true).getSustenances()).hasSize(1); }
        @Test void rowsUpdated_lowerChars() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(5),List.of(),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(false).getCharacters()).hasSize(1); }
        @Test void rowsUpdated_lowerBuildings() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(96),List.of(),List.of(),Era.I,1)); assertThat(model.getCardRow(false).getBuildings()).hasSize(1); }
        @Test void rowsUpdated_lowerEvents() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(84),List.of(),Era.I,1)); assertThat(model.getCardRow(false).getEvents()).hasSize(1); }
        @Test void rowsUpdated_lowerSust() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(87),Era.I,1)); assertThat(model.getCardRow(false).getSustenances()).hasSize(1); }
        @Test void rowsUpdated_clearsOldRows() throws Exception {
            setupForRows();
            model.getCardRow(false).addCharacterCard(new ClientHunter(0,Era.I,"HUNTER",false));
            model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(5),List.of(),List.of(),List.of(),Era.I,1));
            assertThat(model.getCardRow(false).getCharacters().get(0).getId()).isEqualTo(5);
        }
        @Test void rowsUpdated_callsShowDelta() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,1)); verify(mockObserver).showDelta(isA(RowsUpdatedEvent.class)); }
        @Test void rowsUpdated_callsShowBoard() throws Exception { setupForRows(); model.visit(rowsEvent(List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),List.of(),Era.I,1)); verify(mockObserver).showBoard(any(),any(),any(),any(),any(),anyInt(),any(),any()); }

        // ── visit(HuntResolvedEvent) ───────────────────────────────────────

        @Test void hunt_updatesPP() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new HuntResolvedEvent(Map.of("anna",2),Map.of()));
            assertThat(anna.getPP()).isEqualTo(2);
        }
        @Test void hunt_updatesFood() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new HuntResolvedEvent(Map.of(),Map.of("anna",3)));
            assertThat(anna.getFood()).isEqualTo(3);
        }
        @Test void hunt_emptyMaps_noChange() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new HuntResolvedEvent(Map.of(),Map.of()));
            assertAll(() -> assertThat(anna.getPP()).isZero(), () -> assertThat(anna.getFood()).isZero());
        }
        @Test void hunt_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new HuntResolvedEvent(Map.of(),Map.of()));
            verify(mockObserver).showDelta(isA(HuntResolvedEvent.class));
        }

        // ── visit(SustenanceResolvedEvent) ────────────────────────────────

        @Test void sustenance_updatesPP() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new SustenanceResolvedEvent(Map.of("anna",-3),Map.of()));
            assertThat(anna.getPP()).isEqualTo(-3);
        }
        @Test void sustenance_updatesFood() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); anna.addFood(5); injectPlayers(anna);
            model.visit(new SustenanceResolvedEvent(Map.of(),Map.of("anna",-2)));
            assertThat(anna.getFood()).isEqualTo(3);
        }
        @Test void sustenance_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new SustenanceResolvedEvent(Map.of(),Map.of()));
            verify(mockObserver).showDelta(isA(SustenanceResolvedEvent.class));
        }

        // ── visit(CavePaintingResolvedEvent) ──────────────────────────────

        @Test void cavePainting_updatesPP() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new CavePaintingResolvedEvent(Map.of("anna",-2)));
            assertThat(anna.getPP()).isEqualTo(-2);
        }
        @Test void cavePainting_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new CavePaintingResolvedEvent(Map.of()));
            verify(mockObserver).showDelta(isA(CavePaintingResolvedEvent.class));
        }

        // ── visit(ShamanicRitualResolvedEvent) ────────────────────────────

        @Test void shamanic_updatesWinners() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED); injectPlayers(anna);
            model.visit(new ShamanicRitualResolvedEvent(Map.of("anna",5),Map.of()));
            assertThat(anna.getPP()).isEqualTo(5);
        }
        @Test void shamanic_updatesLosers() throws Exception {
            ClientPlayer bea = new ClientPlayer("bea",Totem.BLUE); injectPlayers(bea);
            model.visit(new ShamanicRitualResolvedEvent(Map.of(),Map.of("bea",-3)));
            assertThat(bea.getPP()).isEqualTo(-3);
        }
        @Test void shamanic_updatesBoth() throws Exception {
            ClientPlayer anna = new ClientPlayer("anna",Totem.RED);
            ClientPlayer bea  = new ClientPlayer("bea",Totem.BLUE);
            injectPlayers(anna,bea);
            model.visit(new ShamanicRitualResolvedEvent(Map.of("anna",10),Map.of("bea",-5)));
            assertAll(() -> assertThat(anna.getPP()).isEqualTo(10), () -> assertThat(bea.getPP()).isEqualTo(-5));
        }
        @Test void shamanic_callsShowDelta() throws Exception {
            injectPlayers(new ClientPlayer("anna",Totem.RED));
            model.visit(new ShamanicRitualResolvedEvent(Map.of(),Map.of()));
            verify(mockObserver).showDelta(isA(ShamanicRitualResolvedEvent.class));
        }

        // ── notifyError / skip / gameList ──────────────────────────────────

        @Test void notifyError_callsOnError() {
            GameException ex = new GameException("test"){};
            model.notifyError(ex);
            verify(mockObserver).onError(ex);
        }
        @Test void skippedExtraPick_callsShowDelta() {
            model.visit(new SkippedExtraPickEvent("anna"));
            verify(mockObserver).showDelta(isA(SkippedExtraPickEvent.class));
        }
        @Test void gameListEvent_silent_false() {
            ArrayList<GameInfo> games = new ArrayList<>();
            model.visit(new GameListEvent(games,false));
            verify(mockObserver).showEntry(games,false);
        }
        @Test void gameListEvent_silent_true() {
            ArrayList<GameInfo> games = new ArrayList<>();
            model.visit(new GameListEvent(games,true));
            verify(mockObserver).showEntry(games,true);
        }
    }
}

 */