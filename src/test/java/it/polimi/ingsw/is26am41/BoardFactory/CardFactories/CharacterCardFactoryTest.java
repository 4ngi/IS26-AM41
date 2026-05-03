package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;
import it.polimi.ingsw.is26am41.BoardFactory.GameDataLoader;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests per CharacterCardFactory.
 *
 * CharacterCardFactory ha 6 overload create() + createAllCharacterCards().
 * Per ogni overload verifichiamo che i campi del DTO siano effettivamente
 * propagati sull'oggetto creato — non solo che "non esploda".
 *
 * I metodi disponibili su CharacterInterface (da interfaccia reale):
 *   getMinPlayers(), getEra() (da TribeCardInterface), getId() (da TribeCardInterface)
 *
 * Per i campi specifici di ogni tipo (es. stars per Shaman, discount per Builder)
 * non ci sono getter sull'interfaccia CharacterInterface — quei valori vengono
 * verificati indirettamente nei test delle classi concrete (es. BuilderTest).
 */
@DisplayName("CharacterCardFactory")
class CharacterCardFactoryTest {

    private static GameDataDTO data;

    @BeforeAll
    static void loadData() {
        data = new GameDataLoader().load();
    }

    // =========================================================================
    // create(HunterCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(HunterCardDTO)")
    class CreateHunterTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            HunterCardDTO dto = data.HunterCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId(),
                    "id non propagato correttamente");
            assertEquals(Era.valueOf(dto.era), card.getEra(),
                    "era non propagata correttamente");
            assertEquals(dto.minPlayers, card.getMinPlayers(),
                    "minPlayers non propagato correttamente");
        }

        /**
         * Verifica su tutti gli Hunter del JSON: nessuno deve perdere il proprio ID.
         * Se create() mischiasse gli ID tra istanze, qui si vedrebbe.
         */
        @Test
        @DisplayName("ogni Hunter nel JSON ha id distinto dopo la creazione")
        void allHuntersPreserveDistinctIds() {
            long distinctIds = data.HunterCard.stream()
                    .map(dto -> CharacterCardFactory.create(dto).getId())
                    .distinct()
                    .count();
            assertEquals(data.HunterCard.size(), distinctIds,
                    "Alcuni Hunter hanno perso l'ID univoco dopo la creazione");
        }
    }

    // =========================================================================
    // create(ShamanCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(ShamanCardDTO)")
    class CreateShamanTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            ShamanCardDTO dto = data.ShamanCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId());
            assertEquals(Era.valueOf(dto.era), card.getEra());
            assertEquals(dto.minPlayers, card.getMinPlayers());
        }
    }

    // =========================================================================
    // create(BuilderCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(BuilderCardDTO)")
    class CreateBuilderTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            BuilderCardDTO dto = data.BuilderCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId());
            assertEquals(Era.valueOf(dto.era), card.getEra());
            assertEquals(dto.minPlayers, card.getMinPlayers());
        }
    }

    // =========================================================================
    // create(InventorCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(InventorCardDTO)")
    class CreateInventorTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            InventorCardDTO dto = data.InventorCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId());
            assertEquals(Era.valueOf(dto.era), card.getEra());
            assertEquals(dto.minPlayers, card.getMinPlayers());
        }

        /**
         * InventorIconType.fromId() lancia IllegalArgumentException per id sconosciuto.
         * Verifichiamo che tutti gli Inventor nel JSON abbiano un iconType valido,
         * ovvero che la factory non esploda al caricamento reale.
         */
        @Test
        @DisplayName("tutti gli Inventor nel JSON hanno un iconType riconosciuto da InventorIconType")
        void allInventorsHaveValidIconType() {
            assertDoesNotThrow(() ->
                            data.InventorCard.forEach(dto -> CharacterCardFactory.create(dto)),
                    "Almeno un Inventor ha un iconType non riconosciuto da InventorIconType.fromId()");
        }
    }

    // =========================================================================
    // create(ArtistCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(ArtistCardDTO)")
    class CreateArtistTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            ArtistCardDTO dto = data.ArtistCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId());
            assertEquals(Era.valueOf(dto.era), card.getEra());
            assertEquals(dto.minPlayers, card.getMinPlayers());
        }
    }

    // =========================================================================
    // create(GathererCardDTO)
    // =========================================================================

    @Nested
    @DisplayName("create(GathererCardDTO)")
    class CreateGathererTest {

        @Test
        @DisplayName("id, era e minPlayers del DTO sono propagati correttamente")
        void fieldsArePropagated() {
            GathererCardDTO dto = data.GathererCard.get(0);
            CharacterInterface card = CharacterCardFactory.create(dto);

            assertEquals(dto.id, card.getId());
            assertEquals(Era.valueOf(dto.era), card.getEra());
            assertEquals(dto.minPlayers, card.getMinPlayers());
        }
    }

    // =========================================================================
    // createAllCharacterCards
    // =========================================================================

    @Nested
    @DisplayName("createAllCharacterCards")
    class CreateAllTest {

        /**
         * La dimensione della lista risultante deve essere la somma di tutte
         * le liste DTO. Se un loop fosse saltato, il conteggio non tornerebbe.
         */
        @Test
        @DisplayName("la dimensione è la somma di tutte le liste DTO")
        void sizeEqualsSumOfAllDtoLists() {
            int expected = data.HunterCard.size() + data.ShamanCard.size()
                    + data.BuilderCard.size() + data.InventorCard.size()
                    + data.ArtistCard.size() + data.GathererCard.size();

            assertEquals(expected, CharacterCardFactory.createAllCharacterCards(data).size(),
                    "createAllCharacterCards ha dimensione diversa dalla somma dei DTO");
        }

        /**
         * L'ordine di inserimento nel JSON deve corrispondere all'ordine
         * nella lista risultante: i primi N elementi devono essere gli Hunter,
         * i successivi gli Shaman, ecc.
         * Verifichiamo almeno che il primo Hunter nel JSON sia il primo Hunter
         * nella lista risultante (verifica dell'ordine dei loop).
         */
        @Test
        @DisplayName("il primo elemento corrisponde al primo Hunter del JSON")
        void firstElementIsFirstHunter() {
            List<CharacterInterface> all = CharacterCardFactory.createAllCharacterCards(data);
            assertEquals(data.HunterCard.get(0).id, all.get(0).getId(),
                    "Il primo elemento di createAllCharacterCards non è il primo Hunter del JSON");
        }

        /**
         * Tutti e tre le ere devono essere presenti nel risultato finale.
         */
        @Test
        @DisplayName("tutte e tre le ere sono rappresentate nel risultato")
        void allErasRepresented() {
            List<CharacterInterface> all = CharacterCardFactory.createAllCharacterCards(data);
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.I),   "Manca Era I");
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.II),  "Manca Era II");
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.III), "Manca Era III");
        }
    }
}