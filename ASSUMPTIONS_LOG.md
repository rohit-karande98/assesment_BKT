# Assumptions Log

## Problem Statement Assumptions

1. **Port Entry/Exit Detection:** A vessel enters a port when its coordinates move from outside to inside a port's geofence, and exits when moving from inside to outside. Consecutive pings define these transitions.

2. **Anchor-to-Berth Delay:** Defined as the total time a vessel spends within a port's geofence (entry to exit). This represents the time from arrival to departure, which may include anchoring, berthing, and departure processes.

3. **Draft Anomaly Threshold:** Anomalies are defined as draft changes greater than 2 standard deviations from the mean, with a minimum change of 0.1 meters to filter noise. This statistical approach assumes a normal distribution of draft changes.

4. **Port Boundaries:** Port geofences are rectangular bounding boxes. Real-world port boundaries may be irregular, but this simplification is acceptable for the given use case.

5. **Monthly Data:** The pipeline assumes new vessel ping data arrives monthly and is appended to existing files. Historical data is not modified retroactively.

## Technical Assumptions

6. **Data File Locations:** Input data files are located in a `./dataset/` directory relative to the execution root. This follows the problem specification.

7. **CSV Format:** Input files are standard CSV with headers. No special quoting or escape characters are assumed beyond standard CSV handling.

8. **Timestamp Format:** All timestamps are in ISO-8601 UTC format (e.g., 2026-05-01T06:00:00Z). No timezone conversion is required.

9. **Coordinate Precision:** Latitude and longitude values are provided as floating-point numbers with sufficient precision for geospatial calculations.

10. **Vessel Identification:** Vessel IDs are unique and consistent across all pings. No vessel ID changes or mergers are assumed.

## Implementation Assumptions

11. **Memory Constraints:** The dataset size (1,829 pings) is small enough to fit in memory for batch processing. No streaming or chunked processing is required.

12. **Single-Threaded Execution:** The pipeline runs in a single thread. Parallel processing is not implemented but could be added for larger datasets.

13. **Error Handling:** Malformed records are logged and skipped rather than failing the entire pipeline. This ensures partial results are still produced.

14. **Output Format:** Analytical outputs are written as CSV files to an `./output/` directory. This matches the input format for consistency.

## Future Considerations

15. **Scalability:** For larger datasets (millions of pings), the architecture would need horizontal scaling, database storage, and potentially streaming processing.

16. **Real-Time Processing:** The current batch design could be extended to real-time streaming if near-instant insights are required.

17. **Port Boundary Complexity:** If more precise port boundaries are needed, the rectangular model could be replaced with polygon-based geospatial libraries (e.g., JTS, GeoTools).
