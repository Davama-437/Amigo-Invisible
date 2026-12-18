package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AlbumType
import com.example.model.CardDefinition
import com.example.model.CardEmblem
import com.example.model.PackType
import com.example.model.Rarity
import kotlin.random.Random

object CardCatalog {

    val onePieceCards: List<CardDefinition> = listOf(
        // LEGENDARY (2%)
        CardDefinition(
            id = "OP-001",
            album = AlbumType.ONE_PIECE,
            number = 1,
            name = "Monkey D. Luffy",
            subtitle = "Gear 5 · Guerrero de la Liberación",
            rarity = Rarity.LEGENDARY,
            faction = "Sombrero de Paja",
            power = 9800,
            defense = 9200,
            quote = "\"¡Este es mi punto máximo! ¡Tambores de la Liberación!\"",
            emblem = CardEmblem.LIGHTNING_CROWN,
            accentColor = Color(0xFFFFD166),
            secondaryColor = Color(0xFFEF4444),
            anilistId = 40,
            anilistNames = listOf("Monkey D. Luffy", "Luffy Monkey")
        ),
        CardDefinition(
            id = "OP-002",
            album = AlbumType.ONE_PIECE,
            number = 2,
            name = "Shanks el Pelirrojo",
            subtitle = "Emperador · Haki del Rey Supremo",
            rarity = Rarity.LEGENDARY,
            faction = "Piratas del Pelirrojo",
            power = 9700,
            defense = 9100,
            quote = "\"¿Listo para apostar por la nueva era?\"",
            emblem = CardEmblem.TRIPLE_SWORDS,
            accentColor = Color(0xFFDC2626),
            secondaryColor = Color(0xFFF59E0B),
            anilistId = 65,
            anilistNames = listOf("Shanks", "Red-Haired Shanks")
        ),
        CardDefinition(
            id = "OP-003",
            album = AlbumType.ONE_PIECE,
            number = 3,
            name = "Gol D. Roger",
            subtitle = "Rey de los Piratas · Kamusari",
            rarity = Rarity.LEGENDARY,
            faction = "Piratas de Roger",
            power = 9999,
            defense = 9500,
            quote = "\"¿Mi tesoro? Si lo queréis, es vuestro. ¡Buscadlo!\"",
            emblem = CardEmblem.STRAW_HAT,
            accentColor = Color(0xFFFBBF24),
            secondaryColor = Color(0xFF991B1B),
            anilistId = 3579,
            anilistNames = listOf("Gol D. Roger", "Gold Roger")
        ),

        // EPIC (6%)
        CardDefinition(
            id = "OP-004",
            album = AlbumType.ONE_PIECE,
            number = 4,
            name = "Roronoa Zoro",
            subtitle = "Rey del Infierno · Santoryu",
            rarity = Rarity.EPIC,
            faction = "Sombrero de Paja",
            power = 8900,
            defense = 8200,
            quote = "\"Nada... ¡no ha pasado absolutamente nada!\"",
            emblem = CardEmblem.TRIPLE_SWORDS,
            accentColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFF7E22CE),
            anilistId = 61,
            anilistNames = listOf("Roronoa Zoro", "Zoro Roronoa")
        ),
        CardDefinition(
            id = "OP-005",
            album = AlbumType.ONE_PIECE,
            number = 5,
            name = "Trafalgar D. Water Law",
            subtitle = "Cirujano de la Muerte · Ope Ope",
            rarity = Rarity.EPIC,
            faction = "Piratas Heart",
            power = 8700,
            defense = 8100,
            quote = "\"ROOM... ¡K-ROOM: Shock Wille!\"",
            emblem = CardEmblem.SURGEON_ROOM,
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF6366F1),
            anilistId = 3983,
            anilistNames = listOf("Trafalgar Law", "Trafalgar D. Water Law", "Law Trafalgar")
        ),
        CardDefinition(
            id = "OP-006",
            album = AlbumType.ONE_PIECE,
            number = 6,
            name = "Portgas D. Ace",
            subtitle = "Puño de Fuego · Mera Mera",
            rarity = Rarity.EPIC,
            faction = "Piratas de Barbablanca",
            power = 8600,
            defense = 7800,
            quote = "\"¡Gracias por haberme querido tanto!\"",
            emblem = CardEmblem.FLAME_FIST,
            accentColor = Color(0xFFF97316),
            secondaryColor = Color(0xFFDC2626),
            anilistId = 399,
            anilistNames = listOf("Portgas D. Ace", "Ace Portgas")
        ),
        CardDefinition(
            id = "OP-007",
            album = AlbumType.ONE_PIECE,
            number = 7,
            name = "Yamato",
            subtitle = "Deidad Guardiana de Wano",
            rarity = Rarity.EPIC,
            faction = "Alianza Ninja-Pirata",
            power = 8500,
            defense = 8400,
            quote = "\"¡Zarpemos juntos hacia el mar abierto!\"",
            emblem = CardEmblem.DEVIL_FRUIT,
            accentColor = Color(0xFF2DD4BF),
            secondaryColor = Color(0xFFA855F7),
            anilistId = 180295,
            anilistNames = listOf("Yamato")
        ),

        // RARE (14%)
        CardDefinition(
            id = "OP-008",
            album = AlbumType.ONE_PIECE,
            number = 8,
            name = "Vinsmoke Sanji",
            subtitle = "Pierna Negra · Ifrit Jambe",
            rarity = Rarity.RARE,
            faction = "Sombrero de Paja",
            power = 7900,
            defense = 7400,
            quote = "\"Las llamas azules queman mucho más fuerte.\"",
            emblem = CardEmblem.FLAME_FIST,
            accentColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFFF59E0B),
            anilistNames = listOf("Sanji", "Vinsmoke Sanji", "Sanji Vinsmoke")
        ),
        CardDefinition(
            id = "OP-009",
            album = AlbumType.ONE_PIECE,
            number = 9,
            name = "Nico Robin",
            subtitle = "Demonio Fleur · Niña Demonio",
            rarity = Rarity.RARE,
            faction = "Sombrero de Paja",
            power = 7500,
            defense = 7900,
            quote = "\"¡Quiero vivir! ¡Llevadme con vosotros al mar!\"",
            emblem = CardEmblem.DEVIL_FRUIT,
            accentColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFFEC4899),
            anilistNames = listOf("Nico Robin", "Robin Nico")
        ),
        CardDefinition(
            id = "OP-010",
            album = AlbumType.ONE_PIECE,
            number = 10,
            name = "Boa Hancock",
            subtitle = "Emperatriz Pirata · Mero Mero",
            rarity = Rarity.RARE,
            faction = "Piratas Kuja",
            power = 7700,
            defense = 7500,
            quote = "\"Se me perdona todo porque soy hermosa.\"",
            emblem = CardEmblem.LIGHTNING_CROWN,
            accentColor = Color(0xFFF43F5E),
            secondaryColor = Color(0xFF9333EA),
            anilistNames = listOf("Boa Hancock", "Hancock Boa")
        ),
        CardDefinition(
            id = "OP-011",
            album = AlbumType.ONE_PIECE,
            number = 11,
            name = "Sabo",
            subtitle = "Jefe de Estado Mayor · Garra de Dragón",
            rarity = Rarity.RARE,
            faction = "Ejército Revolucionario",
            power = 7800,
            defense = 7600,
            quote = "\"¡La voluntad de Ace sigue ardiendo en mí!\"",
            emblem = CardEmblem.FLAME_FIST,
            accentColor = Color(0xFFEA580C),
            secondaryColor = Color(0xFF2563EB),
            anilistNames = listOf("Sabo")
        ),

        // UNCOMMON (28%)
        CardDefinition(
            id = "OP-012",
            album = AlbumType.ONE_PIECE,
            number = 12,
            name = "Nami",
            subtitle = "Gata Ladrona · Zeus Clima-Tact",
            rarity = Rarity.UNCOMMON,
            faction = "Sombrero de Paja",
            power = 6400,
            defense = 6100,
            quote = "\"¡Voy a dibujar el mapa de todo el mundo!\"",
            emblem = CardEmblem.LIGHTNING_CROWN,
            accentColor = Color(0xFFF97316),
            secondaryColor = Color(0xFF06B6D4),
            anilistNames = listOf("Nami")
        ),
        CardDefinition(
            id = "OP-013",
            album = AlbumType.ONE_PIECE,
            number = 13,
            name = "Jinbe",
            subtitle = "Caballero del Mar · Karate Gyojin",
            rarity = Rarity.UNCOMMON,
            faction = "Sombrero de Paja",
            power = 7100,
            defense = 7600,
            quote = "\"Un timonel digno del futuro Rey de los Piratas.\"",
            emblem = CardEmblem.SURGEON_ROOM,
            accentColor = Color(0xFF0EA5E9),
            secondaryColor = Color(0xFF1E3A8A),
            anilistNames = listOf("Jinbe", "Jinbei", "Jimbei")
        ),
        CardDefinition(
            id = "OP-014",
            album = AlbumType.ONE_PIECE,
            number = 14,
            name = "Franky",
            subtitle = "Cyborg · Radical Beam",
            rarity = Rarity.UNCOMMON,
            faction = "Sombrero de Paja",
            power = 6800,
            defense = 7400,
            quote = "\"¡SUUUUPER! ¡El Thousand Sunny es invencible!\"",
            emblem = CardEmblem.STRAW_HAT,
            accentColor = Color(0xFF06B6D4),
            secondaryColor = Color(0xFFEF4444),
            anilistNames = listOf("Franky", "Cutty Flam")
        ),
        CardDefinition(
            id = "OP-015",
            album = AlbumType.ONE_PIECE,
            number = 15,
            name = "Brook",
            subtitle = "Soul King · Yomi Yomi",
            rarity = Rarity.UNCOMMON,
            faction = "Sombrero de Paja",
            power = 6600,
            defense = 6500,
            quote = "\"¡Yohohoho! ¡Un corte tan frío que congela el alma!\"",
            emblem = CardEmblem.TRIPLE_SWORDS,
            accentColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF334155),
            anilistNames = listOf("Brook")
        ),

        // COMMON (50%)
        CardDefinition(
            id = "OP-016",
            album = AlbumType.ONE_PIECE,
            number = 16,
            name = "Tony Tony Chopper",
            subtitle = "Amante del Algodón de Azúcar",
            rarity = Rarity.COMMON,
            faction = "Sombrero de Paja",
            power = 5100,
            defense = 5800,
            quote = "\"¡No me digas eso, idiota, no me hace feliz!\"",
            emblem = CardEmblem.DEVIL_FRUIT,
            accentColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFF64748B),
            anilistNames = listOf("Tony Tony Chopper", "Chopper Tony Tony")
        ),
        CardDefinition(
            id = "OP-017",
            album = AlbumType.ONE_PIECE,
            number = 17,
            name = "Usopp",
            subtitle = "Dios Usopp · Francotirador",
            rarity = Rarity.COMMON,
            faction = "Sombrero de Paja",
            power = 5300,
            defense = 5200,
            quote = "\"¡Tengo 8.000 seguidores esperándome!\"",
            emblem = CardEmblem.STRAW_HAT,
            accentColor = Color(0xFFEAB308),
            secondaryColor = Color(0xFF475569),
            anilistNames = listOf("Usopp")
        ),
        CardDefinition(
            id = "OP-018",
            album = AlbumType.ONE_PIECE,
            number = 18,
            name = "Buggy el Payaso",
            subtitle = "Emperador Payaso · Bara Bara",
            rarity = Rarity.COMMON,
            faction = "Cross Guild",
            power = 5000,
            defense = 5400,
            quote = "\"¡Con carisma y suerte conquistaré el One Piece!\"",
            emblem = CardEmblem.STRAW_HAT,
            accentColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFF2563EB),
            anilistNames = listOf("Buggy", "Buggy the Clown")
        )
    )

    val jojoCards: List<CardDefinition> = listOf(
        // LEGENDARY (2%)
        CardDefinition(
            id = "JJ-001",
            album = AlbumType.JOJO,
            number = 1,
            name = "Giorno Giovanna",
            subtitle = "Gold Experience Requiem",
            rarity = Rarity.LEGENDARY,
            faction = "Vento Aureo · Passione",
            power = 9999,
            defense = 9800,
            quote = "\"Nunca llegarás a la verdad que ocurrirá. ¡Esto es Réquiem!\"",
            emblem = CardEmblem.GOLD_ARROW,
            accentColor = Color(0xFFFFD166),
            secondaryColor = Color(0xFF9333EA),
            anilistId = 1393,
            anilistNames = listOf("Giorno Giovanna")
        ),
        CardDefinition(
            id = "JJ-002",
            album = AlbumType.JOJO,
            number = 2,
            name = "Jotaro Kujo",
            subtitle = "Star Platinum: The World",
            rarity = Rarity.LEGENDARY,
            faction = "Stardust Crusaders",
            power = 9750,
            defense = 9300,
            quote = "\"Yare yare daze... ¡ORA ORA ORA ORA!\"",
            emblem = CardEmblem.JOESTAR_STAR,
            accentColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFFF59E0B),
            anilistId = 93,
            anilistNames = listOf("Jotaro Kujo", "Joutarou Kuujou")
        ),
        CardDefinition(
            id = "JJ-003",
            album = AlbumType.JOJO,
            number = 3,
            name = "DIO",
            subtitle = "The World · Señor del Tiempo",
            rarity = Rarity.LEGENDARY,
            faction = "Stardust Crusaders",
            power = 9700,
            defense = 9200,
            quote = "\"¡ZA WARUDO! ¡El tiempo se ha detenido! ¡MUDA MUDA!\"",
            emblem = CardEmblem.STAND_CLOCK,
            accentColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFFDC2626),
            anilistId = 103,
            anilistNames = listOf("Dio Brando", "DIO")
        ),

        // EPIC (6%)
        CardDefinition(
            id = "JJ-004",
            album = AlbumType.JOJO,
            number = 4,
            name = "Johnny Joestar",
            subtitle = "Tusk Act 4 · Rotación Infinita",
            rarity = Rarity.EPIC,
            faction = "Steel Ball Run",
            power = 8950,
            defense = 8100,
            quote = "\"Lección 5: el camino más corto siempre es un desvío.\"",
            emblem = CardEmblem.STEEL_BALL,
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFEC4899),
            anilistId = 16905,
            anilistNames = listOf("Johnny Joestar")
        ),
        CardDefinition(
            id = "JJ-005",
            album = AlbumType.JOJO,
            number = 5,
            name = "Yoshikage Kira",
            subtitle = "Killer Queen · Bites the Dust",
            rarity = Rarity.EPIC,
            faction = "Diamond is Unbreakable",
            power = 8700,
            defense = 8300,
            quote = "\"Killer Queen ya tocó esa carta.\"",
            emblem = CardEmblem.KILLER_SKULL,
            accentColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFF6D28D9),
            anilistNames = listOf("Yoshikage Kira", "Kira Yoshikage")
        ),
        CardDefinition(
            id = "JJ-006",
            album = AlbumType.JOJO,
            number = 6,
            name = "Diavolo",
            subtitle = "King Crimson · Epitaph",
            rarity = Rarity.EPIC,
            faction = "Vento Aureo",
            power = 8800,
            defense = 8000,
            quote = "\"Solo quedan los resultados en este mundo.\"",
            emblem = CardEmblem.STAND_CLOCK,
            accentColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFF7E22CE),
            anilistNames = listOf("Diavolo", "Vinegar Doppio")
        ),
        CardDefinition(
            id = "JJ-007",
            album = AlbumType.JOJO,
            number = 7,
            name = "Enrico Pucci",
            subtitle = "Made in Heaven · Gravedad",
            rarity = Rarity.EPIC,
            faction = "Stone Ocean",
            power = 8650,
            defense = 8500,
            quote = "\"El tiempo se acelera hacia el nuevo universo.\"",
            emblem = CardEmblem.STAND_CLOCK,
            accentColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF06B6D4),
            anilistId = 17676,
            anilistNames = listOf("Enrico Pucci", "Pucci Enrico")
        ),

        // RARE (14%)
        CardDefinition(
            id = "JJ-008",
            album = AlbumType.JOJO,
            number = 8,
            name = "Josuke Higashikata",
            subtitle = "Crazy Diamond · Restauración",
            rarity = Rarity.RARE,
            faction = "Diamond is Unbreakable",
            power = 7900,
            defense = 7800,
            quote = "\"¿Qué acabas de decir sobre mi peinado? ¡DORARARA!\"",
            emblem = CardEmblem.CRAZY_HEART,
            accentColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFF3B82F6),
            anilistId = 1392,
            anilistNames = listOf("Josuke Higashikata", "Jousuke Higashikata")
        ),
        CardDefinition(
            id = "JJ-009",
            album = AlbumType.JOJO,
            number = 9,
            name = "Bruno Bucciarati",
            subtitle = "Sticky Fingers · Cremallera",
            rarity = Rarity.RARE,
            faction = "Vento Aureo · Passione",
            power = 7800,
            defense = 7600,
            quote = "\"¡Arrivederci!\"",
            emblem = CardEmblem.GOLD_ARROW,
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF1E40AF),
            anilistNames = listOf("Bruno Bucciarati", "Bruno Buccellati")
        ),
        CardDefinition(
            id = "JJ-010",
            album = AlbumType.JOJO,
            number = 10,
            name = "Jolyne Cujoh",
            subtitle = "Stone Free · Hilos de Acero",
            rarity = Rarity.RARE,
            faction = "Stone Ocean",
            power = 7700,
            defense = 7500,
            quote = "\"¡Voy a romper estas cadenas y escapar de este océano!\"",
            emblem = CardEmblem.JOESTAR_STAR,
            accentColor = Color(0xFF2DD4BF),
            secondaryColor = Color(0xFF1D4ED8),
            anilistNames = listOf("Jolyne Cujoh", "Jolyne Kujo")
        ),
        CardDefinition(
            id = "JJ-011",
            album = AlbumType.JOJO,
            number = 11,
            name = "Joseph Joestar",
            subtitle = "Hermit Purple · Maestro Hamon",
            rarity = Rarity.RARE,
            faction = "Battle Tendency",
            power = 7500,
            defense = 7700,
            quote = "\"Tu próxima frase será: ¡Qué sobre tan increíble!\"",
            emblem = CardEmblem.JOESTAR_STAR,
            accentColor = Color(0xFF6366F1),
            secondaryColor = Color(0xFFEC4899),
            anilistNames = listOf("Joseph Joestar")
        ),

        // UNCOMMON (28%)
        CardDefinition(
            id = "JJ-012",
            album = AlbumType.JOJO,
            number = 12,
            name = "J. P. Polnareff",
            subtitle = "Silver Chariot · Estoque Veloz",
            rarity = Rarity.UNCOMMON,
            faction = "Stardust Crusaders",
            power = 6900,
            defense = 6500,
            quote = "\"¡Bravo! ¡Oh, bravo! ¡La velocidad de la luz!\"",
            emblem = CardEmblem.TRIPLE_SWORDS,
            accentColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF64748B),
            anilistNames = listOf("Jean Pierre Polnareff", "Jean-Pierre Polnareff")
        ),
        CardDefinition(
            id = "JJ-013",
            album = AlbumType.JOJO,
            number = 13,
            name = "Noriaki Kakyoin",
            subtitle = "Hierophant Green · Esmeralda",
            rarity = Rarity.UNCOMMON,
            faction = "Stardust Crusaders",
            power = 6700,
            defense = 6800,
            quote = "\"¡Nadie puede desviar el Emerald Splash!\"",
            emblem = CardEmblem.CRAZY_HEART,
            accentColor = Color(0xFF059669),
            secondaryColor = Color(0xFF14B8A6),
            anilistNames = listOf("Noriaki Kakyoin")
        ),
        CardDefinition(
            id = "JJ-014",
            album = AlbumType.JOJO,
            number = 14,
            name = "Gyro Zeppeli",
            subtitle = "Ball Breaker · Giro Áureo",
            rarity = Rarity.UNCOMMON,
            faction = "Steel Ball Run",
            power = 7000,
            defense = 6700,
            quote = "\"Nyo-ho~ ¡Observa la proporción áurea!\"",
            emblem = CardEmblem.STEEL_BALL,
            accentColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFFEAB308),
            anilistId = 11772,
            anilistNames = listOf("Gyro Zeppeli")
        ),
        CardDefinition(
            id = "JJ-015",
            album = AlbumType.JOJO,
            number = 15,
            name = "Guido Mista",
            subtitle = "Sex Pistols · Balas N.º 1-7",
            rarity = Rarity.UNCOMMON,
            faction = "Vento Aureo",
            power = 6600,
            defense = 6300,
            quote = "\"¡Todo menos el número cuatro!\"",
            emblem = CardEmblem.GOLD_ARROW,
            accentColor = Color(0xFF10B981),
            secondaryColor = Color(0xFFEF4444),
            anilistNames = listOf("Guido Mista")
        ),

        // COMMON (50%)
        CardDefinition(
            id = "JJ-016",
            album = AlbumType.JOJO,
            number = 16,
            name = "Jonathan Joestar",
            subtitle = "Sunlight Yellow Overdrive",
            rarity = Rarity.COMMON,
            faction = "Phantom Blood",
            power = 5400,
            defense = 5900,
            quote = "\"¡Un verdadero caballero jamás retrocede!\"",
            emblem = CardEmblem.JOESTAR_STAR,
            accentColor = Color(0xFF60A5FA),
            secondaryColor = Color(0xFF475569),
            anilistNames = listOf("Jonathan Joestar")
        ),
        CardDefinition(
            id = "JJ-017",
            album = AlbumType.JOJO,
            number = 17,
            name = "Rohan Kishibe",
            subtitle = "Heaven's Door · Mangaka",
            rarity = Rarity.COMMON,
            faction = "Diamond is Unbreakable",
            power = 5200,
            defense = 5600,
            quote = "\"¡Me niego rotundamente! (Daga kotowaru)\"",
            emblem = CardEmblem.KILLER_SKULL,
            accentColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF475569),
            anilistNames = listOf("Rohan Kishibe")
        ),
        CardDefinition(
            id = "JJ-018",
            album = AlbumType.JOJO,
            number = 18,
            name = "Robert E. O. Speedwagon",
            subtitle = "Fundación Speedwagon",
            rarity = Rarity.COMMON,
            faction = "Phantom Blood",
            power = 4900,
            defense = 6500,
            quote = "\"¡Incluso Speedwagon está asustado!\"",
            emblem = CardEmblem.STEEL_BALL,
            accentColor = Color(0xFF94A3B8),
            secondaryColor = Color(0xFF334155),
            anilistNames = listOf("Robert E. O. Speedwagon", "Robert E.O. Speedwagon", "Speedwagon")
        )
    )

    val allCards: List<CardDefinition> = onePieceCards + jojoCards

    private val cardsById: Map<String, CardDefinition> = allCards.associateBy { it.id }

    fun findById(id: String): CardDefinition? = cardsById[id]

    fun cardsForAlbum(album: AlbumType): List<CardDefinition> = when (album) {
        AlbumType.ONE_PIECE -> onePieceCards
        AlbumType.JOJO -> jojoCards
    }

    /**
     * Rolls a rarity using the exact percentage weights:
     * Común 50.0% (500), Poco Común 28.0% (280), Rara 14.0% (140), Épica 6.0% (60), Legendaria 2.0% (20).
     */
    fun rollRarity(random: Random = Random.Default): Rarity {
        val totalWeight = Rarity.entries.sumOf { it.weight }
        var roll = random.nextInt(totalWeight)
        for (rarity in Rarity.entries) {
            if (roll < rarity.weight) return rarity
            roll -= rarity.weight
        }
        return Rarity.COMMON
    }

    /**
     * Opens a booster pack of 5 cards adhering strictly to each rarity's drop rate.
     */
    fun rollPack(packType: PackType, random: Random = Random.Default): List<CardDefinition> {
        return List(packType.cardsPerPack) { slotIndex ->
            val rarity = rollRarity(random)
            val targetAlbum = when (packType) {
                PackType.ONE_PIECE -> AlbumType.ONE_PIECE
                PackType.JOJO -> AlbumType.JOJO
                PackType.MIXED -> {
                    if (slotIndex == 0) AlbumType.ONE_PIECE
                    else if (slotIndex == 1) AlbumType.JOJO
                    else if (random.nextBoolean()) AlbumType.ONE_PIECE else AlbumType.JOJO
                }
            }
            val pool = cardsForAlbum(targetAlbum).filter { it.rarity == rarity }
            pool[random.nextInt(pool.size)]
        }
    }
}
