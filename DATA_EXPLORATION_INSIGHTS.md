# Data Exploration Insights

## What We Found in the Data

### Vessel Tracking Data
- **1,829 tracking records** from multiple ships in May 2026
- **Global coverage** - ships tracked worldwide
- **Speed data** - ranges from 0 (stopped) to 19 knots (moving)
- **Draft measurements** - from 8.5 to 18.5 meters (cargo loading indicator)

### Port Information
- **8 major ports** - NYC, Rotterdam, Singapore, Los Angeles, Shanghai, Hamburg, Tokyo, Sydney
- **Simple boundaries** - rectangular areas for each port
- **Cost data** - daily berth fees from $2,400 to $4,200

## Key Observations

### Data Quality
- **Complete data** - no missing values found
- **Needs sorting** - timestamps not in order, requires processing
- **Global spread** - ships tracked across all continents

### Patterns Discovered
- **Zero speed = stopped** - helps identify when ships are in port
- **Draft changes** - indicate cargo loading/unloading activities
- **Port clusters** - most activity near major shipping hubs

## Why This Approach Works

### Processing Strategy
- **Monthly batches** - perfect for the data size and business needs
- **Simple port boundaries** - rectangular areas work well for detection
- **Statistical anomalies** - standard deviation method catches unusual draft changes
- **State tracking** - follows each ship's journey through ports

### Benefits
- **Manageable scale** - small enough to process quickly
- **Clear patterns** - easy to spot port visits and cargo operations
- **Reliable data** - consistent format and complete records
