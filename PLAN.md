# LogiWhale Data Engineering Pipeline - Implementation Plan

## Project Overview
Build a robust, modular Java/Gradle data engineering pipeline to process maritime vessel telemetry data and generate analytical insights for port optimization.

## Core Requirements
1. **Analytical Data Views:**
   - Average "Anchor-to-Berth" delay time by port and calendar month
   - Top 10 vessels with largest draft anomalies outside port zones

2. **Deliverables:**
   - Java/Gradle project with modular design
   - Unit tests (TDD approach)
   - Production architecture view (<500 words)
   - Data exploration insights
   - Assumptions log
   - Crontab configuration for monthly execution

3. **Technical Constraints:**
   - Use relative paths to `./dataset/` directory
   - Handle unsorted vessel ping data by timestamp
   - Follow YAGNI, KISS, and clean coding principles
   - Clear separation of concerns (ingestion, transformation, validation)

## Implementation Plan

### Phase 1: Project Setup & Structure
- **Gradle build configuration** with Java 17+
- **Package structure:**
  - `com.logiwhale.pipeline.model` - Data models
  - `com.logiwhale.pipeline.ingestion` - CSV readers
  - `com.logiwhale.pipeline.transformation` - Business logic
  - `com.logiwhale.pipeline.analytics` - Analytical calculations
  - `com.logiwhale.pipeline.util` - Utilities (date, geospatial)
- **Test structure:** Mirror main package structure

### Phase 2: Data Models
- `Port` class: port_id, port_name, lat_min, lat_max, lon_min, lon_max, daily_berth_cost
- `VesselPing` class: vessel_id, timestamp, latitude, longitude, current_draft_meters, speed_knots
- `PortVisit` class: vessel_id, port_id, entry_time, exit_time, duration_hours

### Phase 3: Data Ingestion
- CSV reader for `port_geofences.csv` with validation
- CSV reader for `vessel_pings.csv` with:
  - ISO-8601 timestamp parsing
  - Float parsing for coordinates and metrics
  - Error handling for malformed rows

### Phase 4: Core Business Logic
- **Geospatial detection:** Check if vessel coordinates are within port boundaries
- **State tracking:** Detect port entries/exits by comparing consecutive pings
- **Time calculations:** Calculate duration between entry and exit

### Phase 5: Analytics Engine
- **Anchor-to-Berth delay:** Calculate average wait times grouped by port and month
- **Draft anomaly detection:** Identify sudden draft changes outside port zones using statistical deviation

### Phase 6: Testing Strategy
- Unit tests for CSV parsing (edge cases, malformed data)
- Unit tests for geospatial boundary checks
- Unit tests for state transition logic
- Integration tests with sample dataset

### Phase 7: Orchestration
- Main entry point class with relative path resolution
- Crontab configuration: `0 0 1 * *` (monthly on 1st day)
- Output CSV generation for analytical views

### Phase 8: Documentation
- **Production Architecture:** Cloud deployment view (AWS/GCP), data lake, batch processing
- **Data Exploration:** Insights from dataset analysis (data quality, patterns)
- **Assumptions Log:** Document all assumptions beyond problem statement

## Key Assumptions to Document
1. Vessel pings may have gaps; consecutive pings define state transitions
2. "Anchor-to-Berth" = time from first port entry to first speed=0 ping
3. Draft anomaly = change > 2 standard deviations from mean
4. Port boundaries are rectangular (simplified geospatial model)
5. Monthly execution assumes new data appended to existing file

## Data Schema Reference

### port_geofences.csv
| Field | Type | Description |
|-------|------|-------------|
| port_id | String | Unique identifier for the port |
| port_name | String | Human-readable name of the port |
| lat_min | Float | Minimum latitude boundary edge |
| lat_max | Float | Maximum latitude boundary edge |
| lon_min | Float | Minimum longitude boundary edge |
| lon_max | Float | Maximum longitude boundary edge |
| daily_berth_cost | Integer | Daily cost incurred when a ship is docked |

### vessel_pings.csv
| Field | Type | Description |
|-------|------|-------------|
| vessel_id | String | Unique identifier for the ship |
| timestamp | String | ISO-8601 formatted UTC date-time string |
| latitude | Float | Current latitude coordinate of the vessel |
| longitude | Float | Current longitude coordinate of the vessel |
| current_draft_meters | Float | The depth of the hull below the water (changes with load) |
| speed_knots | Float | Current speed of the vessel in knots |

## Geospatial Logic
A vessel is considered "inside" a port if its coordinates satisfy:
```
lat_min <= latitude <= lat_max AND lon_min <= longitude <= lon_max
```

## Output Specifications
1. **anchor_to_berth_delays.csv**: Average delay times by port and month
2. **draft_anomalies.csv**: Top 10 vessels with largest draft changes outside ports
