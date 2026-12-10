package com.example.minicompanion

// Sample data only. Names, prices and availability are illustrative.

enum class Region(val label: String) { GR("Greece"), UK("United Kingdom"), US("United States") }

enum class Brand(val label: String, val regions: Set<Region>) {
    GW("Games Workshop", Region.values().toSet()),
    WL("Warlord Games", Region.values().toSet()),
    VA("Vallejo", Region.values().toSet()),
    AP("Army Painter", Region.values().toSet()),
    AK("AK Interactive", setOf(Region.GR, Region.UK)),
    PA("Pro Acryl", setOf(Region.US)),
    GS("Green Stuff World", Region.values().toSet()),
    KR("Kromlech", Region.values().toSet()),
    AF("Archie's Forge", setOf(Region.UK))
}

/** A cheaper alternative paint from another brand. */
data class Alt(val brand: Brand, val name: String, val price: Double, val color: Long)

/**
 * compat, scheme and popularity are 0..100 inputs that the recommender combines into a match score.
 * In a real app they would come from tagged compatibility data, the user's chosen paint scheme,
 * and how often other users pick the item for the same model.
 */
data class Product(
    val brand: Brand,
    val name: String,
    val price: Double,
    val compat: Int,
    val scheme: Int,
    val popularity: Int,
    val reason: String,
    val warning: String? = null,
    val alt: Alt? = null,
    val color: Long? = null // paint colour for the swatch
)

/** A colour scheme for a model, with the paints needed for it. */
data class Scheme(val name: String, val paints: List<Product>)

data class Tutorial(val title: String, val query: String, val length: String)

data class Model(
    val id: String,
    val brand: Brand,
    val name: String,
    val game: String,
    val spec: String,
    val parts: List<Product>,
    val schemes: List<Scheme>,
    val tutorials: List<Tutorial>,
    val primers: List<Product> = emptyList()
) {
    val paints: List<Product> get() = schemes.flatMap { it.paints }
}

val TOOLS = listOf(
    Product(Brand.GW, "Fine Detail Cutters", 16.0, 95, 85, 85, "Cut parts from the sprue cleanly."),
    Product(Brand.AP, "Precision Hobby Knife", 7.0, 90, 80, 75, "Removes mould lines from plastic."),
    Product(Brand.GS, "Sculpting Tool Set", 12.0, 0, 70, 65, "")
)

val BRUSHES = listOf(
    Product(Brand.GW, "Layer Brush (small)", 6.0, 95, 90, 85, "Edge highlights and fine detail."),
    Product(Brand.AP, "Hobby Brush, Detail", 5.0, 90, 80, 80, "Good value for base coats and detail."),
    Product(Brand.GS, "Sable Brush Set", 18.0, 80, 75, 70, "Higher-end set for careful highlighting.")
)

private fun paint(role: String, gw: String, price: Double, col: Long, c: Int, s: Int, p: Int, why: String, alt: Alt) =
    Product(Brand.GW, "$role: $gw", price, c, s, p, why, alt = alt, color = col)

private val SHADE = Alt(Brand.AP, "Dark Tone wash", 3.2, 0xFF222222)
private val EARTH = Alt(Brand.AP, "Strong Tone wash", 3.2, 0xFF6B4A2B)
private val SKIN = Alt(Brand.VA, "Basic Skin Tone", 2.6, 0xFFD9A77C)
private val STEEL = Alt(Brand.AK, "Steel (3rd Gen)", 2.9, 0xFF9AA0A6)
private val GOLD = Alt(Brand.PA, "Bright Gold", 3.1, 0xFFD9B650)

val MODELS = listOf(
    Model(
        "int", Brand.GW, "Space Marines Intercessors", "Warhammer 40,000", "32 mm infantry, plastic kit",
        parts = listOf(
            Product(Brand.KR, "Ornate shoulder pad set (10)", 14.0, 100, 80, 90, "Popular upgrade for this kit and sized for 32 mm marines."),
            Product(Brand.AF, "Alternative head set (5)", 12.0, 90, 75, 85, "Often bought together with custom shoulder pads."),
            Product(Brand.KR, "Grenade and pouch bits", 9.0, 90, 50, 55, "Fits the kit, but suits veteran-style builds more than a plain battle line.")
        ),
        schemes = listOf(
            Scheme("Blue armour, gold trim", listOf(
                paint("Armour base coat", "Macragge Blue", 4.2, 0xFF0D407F, 100, 90, 90, "The usual base for a blue armour scheme.", Alt(Brand.VA, "Ultramarine (Model Color)", 2.6, 0xFF1F3F9C)),
                paint("Shade", "Nuln Oil", 4.5, 0xFF1B1B1D, 95, 85, 85, "Adds depth in the recesses of the armour.", SHADE),
                paint("Weapons and vents", "Leadbelcher", 4.2, 0xFF888D8F, 90, 80, 85, "Metal for bolters and exhaust vents.", STEEL),
                paint("Gold trim", "Retributor Armour", 4.2, 0xFFC9A24B, 85, 75, 80, "Matches the gold trim in your scheme.", GOLD)
            )),
            Scheme("Crimson armour, bone trim", listOf(
                paint("Armour base coat", "Mephiston Red", 4.2, 0xFF9A1115, 100, 90, 80, "A strong base for red armour.", Alt(Brand.VA, "Flat Red", 2.6, 0xFFB3262B)),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 90, 85, 85, "A warm shade that keeps red looking rich.", EARTH),
                paint("Bone trim", "Ushabti Bone", 4.2, 0xFFBEB78A, 85, 80, 75, "Bone trim contrasts well with crimson.", Alt(Brand.VA, "Bone White", 2.6, 0xFFD8D1B0))
            )),
            Scheme("Dark green armour, bone trim", listOf(
                paint("Armour base coat", "Caliban Green", 4.2, 0xFF00401A, 100, 90, 75, "A deep green base for a classic dark armour look.", Alt(Brand.VA, "Dark Green", 2.6, 0xFF1F4D2B)),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 90, 85, 80, "A warm shade that keeps green looking rich.", Alt(Brand.AP, "Strong Tone wash", 3.2, 0xFF6B4A2B)),
                paint("Bone trim", "Ushabti Bone", 4.2, 0xFFBEB78A, 85, 80, 75, "Bone trim contrasts well with dark green.", Alt(Brand.VA, "Bone White", 2.6, 0xFFD8D1B0))
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Chaos Black Spray", 19.0, 95, 90, 90, "Black primer gives deep shadows and makes blue armour look rich.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A),
            Product(Brand.GW, "Wraithbone Spray", 19.0, 80, 75, 75, "A light bone primer helps bright colours like red and gold stand out.", alt = Alt(Brand.AP, "Colour Primer, Skeleton Bone", 13.0, 0xFFD6CDA4), color = 0xFFD6CDA4)
        ),
        tutorials = listOf(
            Tutorial("Painting blue Intercessors step by step", "paint ultramarines intercessors tutorial", "12 min"),
            Tutorial("Edge highlighting power armour", "edge highlighting space marine tutorial", "9 min"),
            Tutorial("Fitting conversion shoulder pads", "space marine shoulder pad conversion tutorial", "7 min")
        )
    ),
    Model(
        "nec", Brand.GW, "Necron Warriors", "Warhammer 40,000", "32 mm infantry, plastic kit",
        parts = listOf(
            Product(Brand.AF, "Cabling and glyph accessories", 11.0, 70, 60, 65, "Few third-party parts exist for this kit, so confidence is lower.", "Check the part fits the 32 mm base before buying.")
        ),
        schemes = listOf(
            Scheme("Metal bodies, green glow", listOf(
                paint("Metal body", "Leadbelcher", 4.2, 0xFF888D8F, 100, 90, 80, "Base metal for the whole model.", STEEL),
                paint("Wash", "Nuln Oil", 4.5, 0xFF1B1B1D, 95, 85, 75, "Darkens joints and panel lines.", SHADE),
                paint("Glow effect", "Warpstone Glow", 4.2, 0xFF3C9C3A, 80, 75, 85, "Gives the green glow on weapons and eyes.", Alt(Brand.VA, "Fluorescent Green", 2.8, 0xFF4CD04A))
            )),
            Scheme("Gold dynasty, blue accents", listOf(
                paint("Gold body", "Retributor Armour", 4.2, 0xFFC9A24B, 90, 85, 75, "A rich gold for a royal-looking dynasty.", GOLD),
                paint("Blue accents", "Kantor Blue", 4.2, 0xFF02134E, 85, 80, 70, "Deep blue for cloth and panels.", Alt(Brand.VA, "Dark Blue", 2.6, 0xFF1D2A66)),
                paint("Wash", "Nuln Oil", 4.5, 0xFF1B1B1D, 90, 80, 75, "Gives the gold depth.", SHADE)
            )),
            Scheme("Black bodies, red glow", listOf(
                paint("Body", "Abaddon Black", 3.9, 0xFF101010, 95, 90, 70, "A black base makes the red glow stand out.", Alt(Brand.VA, "Black", 2.6, 0xFF101010)),
                paint("Glow effect", "Mephiston Red", 4.2, 0xFF9A1115, 85, 80, 75, "Gives the red glow on weapons and eyes.", Alt(Brand.VA, "Flat Red", 2.6, 0xFFB3262B)),
                paint("Metal accents", "Leadbelcher", 4.2, 0xFF888D8F, 85, 80, 80, "Metal accents break up the black.", Alt(Brand.AK, "Steel (3rd Gen)", 2.9, 0xFF9AA0A6))
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Chaos Black Spray", 19.0, 95, 90, 85, "Black is the standard base for metallic bodies.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A),
            Product(Brand.GW, "Grey Seer Spray", 19.0, 80, 75, 70, "A grey primer keeps metals and glow effects bright.", alt = Alt(Brand.VA, "Surface Primer, Grey", 11.5, 0xFF8A8D8F), color = 0xFFB8B8B4)
        ),
        tutorials = listOf(
            Tutorial("Painting Necron Warriors quickly", "paint necron warriors tutorial", "10 min"),
            Tutorial("Glowing green weapons", "necron green glow tutorial", "8 min")
        )
    ),
    Model(
        "par", Brand.WL, "British Paratroopers", "Bolt Action", "28 mm infantry, plastic and metal",
        parts = listOf(
            Product(Brand.KR, "28 mm head swap set (6)", 11.0, 60, 55, 60, "Possible match only. Few conversion sets target this range.", "Scale check: confirm head size against the kit before buying.")
        ),
        schemes = listOf(
            Scheme("Olive camouflage smocks", listOf(
                paint("Smock base", "Castellan Green", 4.2, 0xFF264715, 95, 85, 80, "A good base for olive field clothing.", Alt(Brand.AP, "Army Green", 2.7, 0xFF4B5320)),
                paint("Skin", "Kislev Flesh", 4.2, 0xFFD1A570, 90, 80, 75, "Natural skin tone for hands and faces.", SKIN),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 90, 75, 75, "Warm shade that suits cloth and webbing.", EARTH)
            )),
            Scheme("Desert tan uniforms", listOf(
                paint("Uniform base", "Zandri Dust", 4.2, 0xFF9E915C, 90, 85, 70, "A sandy base for desert uniforms.", Alt(Brand.AP, "Desert Yellow", 2.7, 0xFFC8AE74)),
                paint("Skin", "Kislev Flesh", 4.2, 0xFFD1A570, 90, 80, 75, "Natural skin tone for hands and faces.", SKIN),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 90, 75, 75, "Warm shade that suits cloth and webbing.", EARTH)
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Wraithbone Spray", 19.0, 85, 80, 75, "A light primer suits olive and sand uniforms.", alt = Alt(Brand.AP, "Colour Primer, Matt White", 13.0, 0xFFF2F2EE), color = 0xFFD6CDA4),
            Product(Brand.GW, "Chaos Black Spray", 19.0, 75, 70, 70, "A dark primer gives contrast under camouflage.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A)
        ),
        tutorials = listOf(
            Tutorial("Painting WW2 paratroopers", "paint bolt action paratroopers tutorial", "14 min"),
            Tutorial("Camouflage smocks made simple", "paint camouflage smock miniature tutorial", "11 min")
        )
    ),
    Model(
        "ger", Brand.WL, "Late War German Infantry", "Bolt Action", "28 mm infantry, plastic kit",
        parts = emptyList(),
        schemes = listOf(
            Scheme("Field grey uniforms", listOf(
                paint("Uniform base", "Mechanicus Standard Grey", 4.2, 0xFF3D4B4D, 95, 85, 75, "A common choice for field grey uniforms.", Alt(Brand.PA, "Slate Grey", 3.0, 0xFF59656B)),
                paint("Skin", "Kislev Flesh", 4.2, 0xFFD1A570, 90, 80, 75, "Natural skin tone for hands and faces.", SKIN),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 85, 75, 75, "Warm shade that suits cloth and leather.", EARTH)
            )),
            Scheme("Green camouflage smocks", listOf(
                paint("Smock base", "Death Guard Green", 4.2, 0xFF6F7B4A, 90, 80, 70, "A muted green for late-war camouflage.", Alt(Brand.AP, "Army Green", 2.7, 0xFF4B5320)),
                paint("Skin", "Kislev Flesh", 4.2, 0xFFD1A570, 90, 80, 75, "Natural skin tone for hands and faces.", SKIN),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 85, 75, 75, "Warm shade that suits cloth and leather.", EARTH)
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Grey Seer Spray", 19.0, 90, 85, 75, "A grey primer suits field grey uniforms.", alt = Alt(Brand.VA, "Surface Primer, Grey", 11.5, 0xFF8A8D8F), color = 0xFFB8B8B4),
            Product(Brand.GW, "Chaos Black Spray", 19.0, 80, 70, 70, "A dark primer works well under darker uniforms.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A)
        ),
        tutorials = listOf(
            Tutorial("Painting German infantry fast", "paint bolt action german infantry tutorial", "13 min"),
            Tutorial("Field grey uniforms", "paint field grey miniature tutorial", "9 min")
        )
    ),
    Model(
        "ork", Brand.GW, "Ork Boyz", "Warhammer 40,000", "32 mm infantry, plastic kit",
        parts = listOf(
            Product(Brand.KR, "Orc trophy and banner bits (6)", 13.0, 75, 60, 70, "Trophy racks and banners add character to a mob.", "Confirm the part fits the scale of the kit before buying.")
        ),
        schemes = listOf(
            Scheme("Green skin, red clan armour", listOf(
                paint("Skin base", "Waaagh! Flesh", 4.2, 0xFF1E5A2D, 100, 90, 90, "The usual base for classic green skin.", Alt(Brand.AP, "Goblin Green", 2.7, 0xFF2E6B35)),
                paint("Armour", "Khorne Red", 4.2, 0xFF6A0E10, 90, 85, 80, "A dark red for clan armour and cloth.", Alt(Brand.VA, "Flat Red", 2.6, 0xFFB3262B)),
                paint("Metal", "Leadbelcher", 4.2, 0xFF888D8F, 90, 80, 85, "Rough metal for choppas and shootas.", Alt(Brand.AK, "Steel (3rd Gen)", 2.9, 0xFF9AA0A6))
            )),
            Scheme("Green skin, yellow and black clan", listOf(
                paint("Skin base", "Waaagh! Flesh", 4.2, 0xFF1E5A2D, 100, 90, 90, "The usual base for classic green skin.", Alt(Brand.AP, "Goblin Green", 2.7, 0xFF2E6B35)),
                paint("Yellow armour", "Averland Sunset", 4.2, 0xFFB8861B, 90, 85, 75, "A strong yellow for armour and banners.", Alt(Brand.AP, "Daemonic Yellow", 2.7, 0xFFE7C61B)),
                paint("Black checks", "Abaddon Black", 3.9, 0xFF101010, 85, 80, 75, "Black checks and trim for the yellow.", Alt(Brand.VA, "Black", 2.6, 0xFF101010))
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Chaos Black Spray", 19.0, 90, 85, 80, "Black primer gives depth under green skin.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A),
            Product(Brand.GW, "Wraithbone Spray", 19.0, 80, 75, 75, "A light primer helps yellow stay bright.", alt = Alt(Brand.AP, "Colour Primer, Skeleton Bone", 13.0, 0xFFD6CDA4), color = 0xFFD6CDA4)
        ),
        tutorials = listOf(
            Tutorial("Painting Ork Boyz quickly", "paint ork boyz tutorial", "11 min"),
            Tutorial("Painting green skin", "paint ork green skin tutorial", "8 min")
        )
    ),
    Model(
        "rom", Brand.WL, "Roman Legionaries", "Hail Caesar", "28 mm infantry, plastic kit",
        parts = listOf(
            Product(Brand.AF, "Plume and crest set (10)", 10.0, 65, 65, 60, "Alternative helmet crests for centurions and officers.", "Check the crest fits the helmet in your kit.")
        ),
        schemes = listOf(
            Scheme("Red tunics, steel armour", listOf(
                paint("Tunic", "Mephiston Red", 4.2, 0xFF9A1115, 95, 90, 85, "A classic red for legionary tunics.", Alt(Brand.VA, "Flat Red", 2.6, 0xFFB3262B)),
                paint("Armour", "Leadbelcher", 4.2, 0xFF888D8F, 90, 85, 85, "Steel armour and helmets.", Alt(Brand.AK, "Steel (3rd Gen)", 2.9, 0xFF9AA0A6)),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 85, 80, 80, "Warm shade for cloth and leather.", Alt(Brand.AP, "Strong Tone wash", 3.2, 0xFF6B4A2B))
            )),
            Scheme("Faded red tunics, bronze armour", listOf(
                paint("Tunic", "Khorne Red", 4.2, 0xFF6A0E10, 90, 85, 75, "A deeper, faded red for a campaign-worn look.", Alt(Brand.VA, "Flat Red", 2.6, 0xFFB3262B)),
                paint("Bronze armour", "Balthasar Gold", 4.2, 0xFF8B6B2F, 90, 80, 75, "Metallic bronze for armour and helmets.", Alt(Brand.VA, "Bright Bronze", 2.7, 0xFFA0722C)),
                paint("Shade", "Agrax Earthshade", 4.5, 0xFF5A4630, 85, 80, 80, "Warm shade for cloth and leather.", Alt(Brand.AP, "Strong Tone wash", 3.2, 0xFF6B4A2B))
            ))
        ),
        primers = listOf(
            Product(Brand.GW, "Wraithbone Spray", 19.0, 85, 80, 75, "A light primer keeps red and bronze bright.", alt = Alt(Brand.AP, "Colour Primer, Matt White", 13.0, 0xFFF2F2EE), color = 0xFFD6CDA4),
            Product(Brand.GW, "Chaos Black Spray", 19.0, 70, 65, 65, "A dark primer deepens the shadows on armour.", alt = Alt(Brand.AP, "Colour Primer, Matt Black", 13.0, 0xFF111111), color = 0xFF1A1A1A)
        ),
        tutorials = listOf(
            Tutorial("Painting Roman legionaries", "paint hail caesar roman legionaries tutorial", "12 min"),
            Tutorial("Painting red tunics", "paint red tunic miniature tutorial", "9 min")
        )
    )
)