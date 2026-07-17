package at.fhooe.sail.cas.map.data.models

object OsmLayerCatalog {

    private const val TABLE_LANDUSE_POLY = "landuse-poly"
    private const val TABLE_ROAD = "road"

    val layers: List<LayerDefinition> = listOf(
        LayerDefinition(6100, TABLE_LANDUSE_POLY, "landuse IN ('residential')"),
        LayerDefinition(6200, TABLE_LANDUSE_POLY, "landuse IN ('forest')"),
        LayerDefinition(6300, TABLE_LANDUSE_POLY, "landuse IN ('farmland', 'meadow')"),
        LayerDefinition(6400, TABLE_LANDUSE_POLY, "landuse IN ('commercial', 'industrial')"),
        LayerDefinition(6500, TABLE_LANDUSE_POLY, "landuse IN ('cemetery')"),
        LayerDefinition(5200, "water-poly", null),
        LayerDefinition(5100, "water-line", null),
        LayerDefinition(4420, TABLE_ROAD, "highway IN ('path', 'footpath')"),
        LayerDefinition(4410, TABLE_ROAD, "highway IN ('track')"),
        LayerDefinition(
            4300,
            TABLE_ROAD,
            "highway IN ('living_street', 'residential', 'unclassified', 'construction', 'service') AND ( tunnel IS NULL OR tunnel <> 'yes')"
        ),
        LayerDefinition(
            4200,
            TABLE_ROAD,
            "highway IN ('primary', 'primary_link', 'secondary', 'secondary_link', 'tertiary') AND ( tunnel IS NULL OR tunnel <> 'yes')"
        ),
        LayerDefinition(4110, TABLE_ROAD, "highway = 'motorway_link' AND ( tunnel IS NULL OR tunnel <> 'yes')"),
        LayerDefinition(4100, TABLE_ROAD, "highway = 'motorway' AND ( tunnel IS NULL OR tunnel <> 'yes')"),
        LayerDefinition(4000, TABLE_ROAD, "tunnel IN ('yes')"),
        LayerDefinition(4900, "railroad", null),
        LayerDefinition(3000, "building", null),
        LayerDefinition(2000, "landuse-point", null),
        LayerDefinition(1000, "verwaltung", null),
    )
}
