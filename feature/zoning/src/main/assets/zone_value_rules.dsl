# Zone value rules (authored in the extended MinCas DSL).
# Format: <ZoneType> near <PoiCategory> gives <int>
# Evaluated per claimed hex against the categories of POIs in gridDisk(hex, 1).
Residential near Park gives 10
Residential near School gives 5
Residential near Factory gives -6
Residential near Bakery gives 3
Commercial near Parking gives 6
Commercial near School gives 4
Commercial near Bakery gives 5
Industrial near Factory gives 4
Industrial near Bakery gives -8
Industrial near Park gives -5
