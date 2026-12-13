# Database — BBSR-explore

This directory contains the MySQL schema, Flyway migrations, and development venue seed data. The current schema and persistence model are described in the [database schema specification](../docs/schema-specification.md).

## Load the development venue seed

Create the local `bbsr_explore` database and apply the Flyway migration before loading the seed. From the repository root, run:

**PowerShell**

```powershell
Get-Content -Raw database/seeds/01_venues_seed.sql | mysql --user=root --password --database=bbsr_explore
```

**Bash**

```bash
mysql --user=root --password --database=bbsr_explore < database/seeds/01_venues_seed.sql
```

Both commands prompt for the MySQL password. Replace `root` with your local MySQL user if needed. You can also run the SQL file in MySQL Workbench or DBeaver after selecting `bbsr_explore`.

The seed is safe to run repeatedly in sequence. It inserts categories only when absent and skips places and images that already exist. Because the current schema has no slug or unique place key, place matching uses `(category_id, place_name)`; do not run multiple copies of the seed concurrently.

## Dataset coverage

[`seeds/venues.json`](seeds/venues.json) is the reviewable source dataset. [`seeds/01_venues_seed.sql`](seeds/01_venues_seed.sql) loads fields supported by the current database schema.

| Category | Venues |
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

## Sources and licensing

- **Coordinates and map links:** OpenStreetMap (© OpenStreetMap contributors, [ODbL](https://www.openstreetmap.org/copyright)). Some coordinates are candidate pins and still need confirmation against the venue feature; see each record's `verification` note before using a point for directions.
- **Venue information:** Public sources are recorded per venue in `sources`. Odisha Tourism is used where it provides a venue profile, such as its [Lingaraj Temple page](https://odishatourism.gov.in/en/places/lingaraj-temple). Prices, hours, amenities, and accessibility that lack reliable confirmation are estimates or marked unknown.
- **Photos:** Four venues currently have no verified venue-specific Commons image. For each included image, the Wikimedia Commons file URL, author, and license are recorded in `venues.json`; the SQL copies the attribution into `place_images.caption`. Preserve that credit when displaying the image. Image licenses are independent of the ODbL data license.

## Schema mapping and data limitations

The JSON records include price tiers, amenities, sources, verification notes, nullable accessibility flags, and photo attribution. The current `places` and `place_images` tables do not have columns for all of that metadata. The SQL stores only fields supported by the schema; the richer metadata remains in `venues.json` for review and future schema work. In particular, the current boolean accessibility and amenity columns cannot represent unknown, so unknown values are stored as `FALSE` in SQL and must not be interpreted as verified absence.

Unconfirmed opening hours are `null` in JSON and SQL `NULL`; they do not mean the venue is open 24/7. This is a development dataset, not an authoritative live directory. Confirm candidate coordinates, hours, prices, amenities, and accessibility before relying on them in user-facing directions or itinerary planning.

## Files

```text
database/
├── migrations/V1__initial_schema.sql
├── seeds/01_venues_seed.sql
├── seeds/venues.json
├── schema.sql
└── README.md
```
