# Collection Choice and Efficiency Rationale (initial)

| Where | Collection | Why this one |
|---|---|---|
| `CityMap.graph` | `Map<Zone, List<Zone>>` (a `LinkedHashMap`) | A city has few roads per zone, so an adjacency list is smaller than a full table of every zone pair. Finding a zone's neighbours is one lookup. `LinkedHashMap` keeps insertion order, so saved files and routes come out the same every run. |
| `CityMap.shortestPath` | `PriorityQueue` | Dijkstra always needs the closest unvisited zone next. A priority queue gives it in O(log n), instead of scanning a list each time. |
| `Zone.bins`, `Depot.fleet`, `Route.stops` | `ArrayList` | These are small, ordered lists that we mostly loop through or add to at the end. Order matters for routes. |
| `RouteOptimizer` pending zones | `LinkedHashSet` | Needs fast "remove this zone once collected" and no duplicates, while keeping a stable order. |
| `Zone` as a `Map` key | `equals` and `hashCode` on the zone name | Zones must be found by name in the hash map, so equal names mean the same zone. |

## Efficiency
- Dijkstra with a priority queue: O((V + E) log V), V = zones, E = roads.
- Route building: each step checks every pending zone with a shortest-path search, so a plan is roughly O(P^2 (V + E) log V), P = zones needing pickup. This is fine for a city-sized data set of tens of zones.

## Known limitation
The optimizer is greedy (nearest zone first, biggest truck first). It is fast and easy to explain, but it is not guaranteed to be the best plan. It can leave a large zone unserved when a different order of pickups would have fitted it, so unserved zones are reported to the user instead of being hidden.
