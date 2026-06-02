# LogiWhale Data Engineering Pipeline

A Java/Gradle data engineering pipeline for processing maritime vessel telemetry data and generating analytical insights for port optimization.

## Overview

This pipeline processes vessel tracking data and port geofences to:
- Calculate average "Anchor-to-Berth" delay times by port and month
- Identify top vessels with draft anomalies outside port zones

## Prerequisites

- Java 17 or higher
- Gradle 8.0 or higher

## Project Structure

```
.
├── build.gradle                          # Gradle build configuration
├── crontab.conf                         # Monthly execution schedule
├── dataset/                             # Input data directory
│   ├── port_geofences.csv              # Port boundary definitions
│   └── vessel_pings.csv                # Vessel telemetry data
├── output/                              # Generated analytical outputs
│   ├── anchor_to_berth_delays.csv      # Delay metrics by port/month
│   └── draft_anomalies.csv            # Top draft anomalies
├── src/
│   ├── main/java/com/logiwhale/pipeline/
│   │   ├── model/                      # Data models
│   │   │   ├── Port.java
│   │   │   ├── VesselPing.java
│   │   │   └── PortVisit.java
│   │   ├── ingestion/                  # CSV readers
│   │   │   ├── PortCsvReader.java
│   │   │   └── VesselPingCsvReader.java
│   │   ├── transformation/             # Business logic
│   │   │   └── PortVisitDetector.java
│   │   ├── analytics/                  # Analytical calculations
│   │   │   ├── AnchorToBerthAnalyzer.java
│   │   │   └── DraftAnomalyDetector.java
│   │   └── PipelineApplication.java    # Main entry point
│   └── test/java/                      # Unit tests
└── docs/                               # Documentation
    ├── PLAN.md
    ├── PRODUCTION_ARCHITECTURE.md
    ├── DATA_EXPLORATION_INSIGHTS.md
    └── ASSUMPTIONS_LOG.md
```

## Execution Flow

### 1. Data Ingestion

**PortCsvReader** reads `dataset/port_geofences.csv`:
- Parses port definitions with geospatial boundaries
- Validates latitude/longitude ranges
- Creates `Port` objects with contains() method for geospatial checks

**VesselPingCsvReader** reads `dataset/vessel_pings.csv`:
- Parses vessel telemetry with ISO-8601 timestamps
- Validates numeric fields (latitude, longitude, draft, speed)
- Skips malformed records with error logging
- Creates `VesselPing` objects

### 2. Port Visit Detection

**PortVisitDetector** processes vessel pings:
- Groups pings by vessel_id
- Sorts each vessel's pings by timestamp
- Detects port entries/exits by comparing consecutive pings
- Uses rectangular geospatial boundaries (lat_min ≤ lat ≤ lat_max AND lon_min ≤ lon ≤ lon_max)
- Creates `PortVisit` objects with entry/exit times and duration

### 3. Analytics Calculation

**AnchorToBerthAnalyzer**:
- Groups port visits by port_id and year-month
- Calculates average delay duration for each group
- Outputs delay metrics with visit counts

**DraftAnomalyDetector**:
- Groups pings by vessel_id and sorts by timestamp
- Calculates draft changes between consecutive pings (outside port zones only)
- Computes mean and standard deviation of draft changes
- Identifies anomalies: changes > mean + 2×stdDev (minimum 0.1m change)
- Returns top N vessels with largest anomalies

### 4. Output Generation

**PipelineApplication** orchestrates the pipeline:
- Reads data from `./dataset/` directory
- Executes all transformation steps
- Writes CSV outputs to `./output/` directory:
  - `anchor_to_berth_delays.csv`: port_id, year, month, average_delay_hours, visit_count
  - `draft_anomalies.csv`: vessel_id, draft_change_meters, draft_before_meters, draft_after_meters, latitude, longitude

## Running the Pipeline

### Build the project
```bash
./gradlew build
```

### Run the pipeline
```bash
./gradlew run
```

### Run tests
```bash
./gradlew test
```

### Create executable JAR
```bash
./gradlew jar
java -jar build/libs/coding-assessment-1.0.0.jar
```

## Scheduled Execution

For monthly automated execution, add to crontab:
```bash
0 0 1 * * cd /path/to/coding-assessment && ./gradlew run > /var/log/logiwhale-pipeline.log 2>&1
```

See `crontab.conf` for the complete configuration.

## Data Schema

### port_geofences.csv
| Field | Type | Description |
|-------|------|-------------|
| port_id | String | Unique port identifier |
| port_name | String | Human-readable port name |
| lat_min | Float | Minimum latitude boundary |
| lat_max | Float | Maximum latitude boundary |
| lon_min | Float | Minimum longitude boundary |
| lon_max | Float | Maximum longitude boundary |
| daily_berth_cost | Integer | Daily docking cost |

### vessel_pings.csv
| Field | Type | Description |
|-------|------|-------------|
| vessel_id | String | Unique vessel identifier |
| timestamp | String | ISO-8601 UTC timestamp |
| latitude | Float | Current latitude |
| longitude | Float | Current longitude |
| current_draft_meters | Float | Hull depth below water |
| speed_knots | Float | Current speed in knots |

## Error Handling

- Malformed CSV records are logged and skipped
- Invalid timestamps (non-ISO-8601) are skipped with error messages
- Missing or non-numeric fields cause record skipping
- Pipeline continues processing valid records

## Testing

Unit tests cover:
- Data model validation
- CSV parsing with edge cases
- Geospatial boundary detection
- State transition logic
- Analytics calculations

Run tests with: `./gradlew test`

## Documentation

- `PLAN.md` - Detailed implementation plan
- `PRODUCTION_ARCHITECTURE.md` - Cloud deployment view
- `DATA_EXPLORATION_INSIGHTS.md` - Dataset analysis
- `ASSUMPTIONS_LOG.md` - All documented assumptions

## Key Design Principles

- **YAGNI/KISS**: Simple, focused implementation
- **TDD**: Unit tests for all core logic
- **Modularity**: Clear separation of concerns
- **Error Resilience**: Graceful handling of malformed data
- **Relative Paths**: Assumes `./dataset/` structure
