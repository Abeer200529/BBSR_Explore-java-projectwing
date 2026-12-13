# Database — BBSR-explore

The database uses MySQL, Flyway migrations, and the JPA entities in the backend. The current schema and persistence model are described in [the schema specification](../docs/schema-specification.md).

## Load the development venue seed

Start with an empty local `bbsr_explore` database and run the backend once so Flyway applies the schema migration. From the repository root, load the repeatable venue seed with:

```powershell
Get-Content -Raw database/seeds/01_venues_seed.sql | mysql --user=root --password --database=bbsr_explore
```

The command prompts for the MySQL password. Replace `root` if your local MySQL user is different. You can also execute the SQL file from MySQL Workbench or DBeaver after selecting `bbsr_explore`.

The script inserts categories with `INSERT IGNORE` and inserts each place/image only when a row with the same category/name or place/image URL is absent. It is safe to run repeatedly in sequence. V1 does not have a unique slug column, so the place key is `(category_id, place_name)`; do not run concurrent copies of the seed.

## Category coverage

`database/seeds/venues.json` is the reviewable source dataset. `01_venues_seed.sql` loads the fields supported by the current schema.

| Category | Places |
|---|---:|
| Cafés and restaurants | 2 |
| Street food outlets | 2 |
| Parks and gardens | 2 |
| Temples and heritage sites | 2 |
| Tourist attractions | 2 |
| Study spaces and libraries | 2 |
| Shopping destinations | 2 |
| Entertainment and recreational venues | 2 |
| Lesser-known local attractions | 2 |
| **Total** | **18** |

## Data sources and licensing

- **Coordinates:** The dataset includes OpenStreetMap search/map links (© OpenStreetMap contributors, ODbL). Some entries are candidate pins rather than checked feature centroids; their JSON `verification` field calls this out. Recheck every point against the actual OSM feature before using it for directions or publishing it as exact.
- **Venue facts:** Odisha Tourism is used where it publishes a venue profile (for example, [Lingaraj Temple](https://odishatourism.gov.in/en/places/lingaraj-temple)). Some categories such as cafés, libraries, and malls are not covered by one official tourism directory, so the per-entry `sources` and `verification` fields identify other public references and unresolved checks. Do not treat an estimate as an official price.
- **Photos:** Included images link to Wikimedia Commons file pages and use the file page's stated license. Author and license URL are included in each `photo.attribution` value and copied into `place_images.caption` by the SQL seed. Do not remove that credit. Some entries have `photo: null` because no exact venue image/license pair was verified; no unrelated photo is substituted.
- **Open data:** OpenStreetMap map data is available under the Open Database License (ODbL); attribute OpenStreetMap contributors when displaying maps or derived data. Image licenses are independent and are recorded per file.

## Data fields and current schema limits

The JSON includes categories, coordinates, price tiers, opening-hours objects, amenities, nullable accessibility flags, sources, verification notes, and photo attribution. The current Issue #6/#7 `places` table persists only its existing columns (including coordinates, numeric price range, opening-hours JSON, and three boolean amenity/accessibility fields). It does not have a slug, price-tier, amenities JSON, source/provenance, or nullable accessibility fields. Rich tags and provenance remain in `venues.json`; the SQL maps unknown accessibility to `FALSE` only because the current columns cannot represent `NULL`. Treat those booleans as unverified until the schema is extended.

Opening hours that could not be confirmed are represented as `null` in JSON and SQL `NULL`, never as 24/7. Verify and fill these before they are used for itinerary feasibility. This is an initial development candidate set, not an authoritative live directory.

## Files

```text
database/
├── migrations/V1__initial_schema.sql
├── seeds/01_venues_seed.sql
├── seeds/venues.json
├── schema.sql
└── README.md
```
