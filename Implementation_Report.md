# Implementation Report

## Individual Contributions

The following table summarizes the actual contributions of each group member, including deviations from the planned responsibilities.
The "implemented components" column should only include major contributions to the respective components (i.e., no bugfixes or small additions to existing components).

| Member   | Implemented Components                                                            | Testing Contributions                                                                        | Additional Work |
|----------|-----------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|----------------|
| Viet Anh | Scenario Parser,CloudHandler, TileMap,                                            | Harvest Caculator, Incidents, Incidents Handler, FarmParser,CloudHandler, EnvironmentHandler |                |
| Gagan    | Creating data classes, Incidents, IncidentsHandler                                | FarmHandler, CloudHandler, EnvironmentHandler, Harvest Calculator ,FarmParser                |                |
| Ozy      | FarmHandler, MachineController, HarvestCalculator, main, Logger, EnvironmentHandler | TileMap, CloudHandler,EnvironmentHandler                                                     |                |
| Titus    | mainParser, MapParser, FarmParser, ScenarioParser                                 | FarmHandler                                                                                  |                |

---

## Adjustments from the Implementation Plan

Starting the implementation as four members, also working as three one day, affected our pace but we never stopped believing.
Our design was powerful enough to solve problems but in the meantime handling farm actions in FarmHandler and MachineController
was very difficult. Testing took more effort than planned. Because the simulation had many details, almost everyone contributed to unit, integration, and system testing.
Logging was stricter than we thought. Making sure every line matched the specification format cost more time.
Integration between modules (especially FarmHandler-MachineController) required extra work and debugging.
In practice, responsibilities overlapped more than planned, but this helped us all understand the full simulation better.

---

## Detailed Timeline

For each student, this section should provide a detailed day-by-day timeline of their activities and progress.

### Anh
- **18.09.2025 - 20.09.2025:**: Scenario Parser, TileMap
- **20.09.2025 - 23.09.2025:**: TileMap , CloudHandler
- **23.09.2025 - 26.09.2025:**: CloudHandler, Unit Testing, Integration Testing
- **26.09.2025 - 29.09.2025:**: Unit Testing, Integration Testing, Bug fixing
- **30.09.2025 - 02.10.2025:**: SystemTesting, Unit Testing, Integration Testing

  I started with parsing and the tile system, then moved to CloudHandler. It was tricky because clouds interact with both farms and incidents, so I spent a lot of time debugging edge cases. Toward the end, I focused on making sure the whole simulation ran smoothly and all parts were connected.

### Gagan
- **18.09.2025 - 20.09.2025:**: Creating data classes
- **20.09.2025 - 23.09.2025:**: All Incidents, Testing for FarmParser ,FarmHandler
- **23.09.2025 - 26.09.2025:**: FarmHandler improvements, Unit Testing, Integration Testing
- **26.09.2025 - 29.09.2025:**: Testing for HarvestCalculator, FarmHandler, CloudHandler
- **30.09.2025 - 02.10.2025:**: Bug fixing, Code optimization, SystemTesting

My main responsibility was incidents, which had to be flexible enough to handle different effects on the farm. After finishing those, I spent most of my time testing and fixing issues when incidents interacted with handlers. Toward the end, I focused on cleaning up the code and making sure the simulation didn’t crash in edge cases.

### Ozy
- **18.09.2025 - 20.09.2025 :**: MainParser, Simulation, Logger, FarmHandler
- **20.09.2025 - 23.09.2025 :**: MachineController, EnvironmentHandler, HarvestCalculator, Unit Testing
- **23.09.2025 - 26.09.2025:**: Unit Testing, Integration Testing, Function improvements, SystemTesting
- **26.09.2025 - 29.09.2025:**: Bug fixing, Code optimization, SystemTesting
- **30.09.2025 - 02.10.2025:**: Bug fixing, SystemTesting

  I worked on the simulation core: FarmHandler, Logger, and the main loop. Later I added MachineController and HarvestCalculator. A lot of my time went into making sure the simulation ran consistently across ticks and that log messages were exactly as required. Toward the end, I was mainly debugging and fixing small inconsistencies in how farms, machines, and incidents interacted.

### Titus
- **18.09.2025 - 20.09.2025 :**: MapParser, FarmParser
- **20.09.2025 - 23.09.2025 :**: FarmParser, ScenarioParser
- **23.09.2025 - 26.09.2025:**: Testing for FarmHandler, CloudHandler
- **26.09.2025 - 29.09.2025:**: Testing for HarvestCalculator, FarmHandler, CloudHandler
- **30.09.2025 - 02.10.2025:**: Bug fixing, Code optimization, SystemTesting

I was mainly focused on parsers for the map, farm, and scenarios. Most of my early time was spent making sure the JSON parsing matched the schemas. Later, I helped with testing, especially to check that parsed data worked correctly with the handlers. At the end, I fixed some parser edge cases and joined in the final system testing.


## Usage of Generative AI

Choose the correct option that applies to each individual student (if you diverted from your initial statement in the implementation plan, make sure to explicitely state it here):

**Anh:**
We used Github Copilot to help us with code snippets and explanations for certain programming concepts. We also used it to generate documentation and comments for our code. We ensured that all generated content was reviewed and modified as necessary to fit our project's requirements.

**Gagan:**
We used Github Copilot to help us with code snippets and explanations for certain programming concepts. We also used it to generate documentation and comments for our code. We ensured that all generated content was reviewed and modified as necessary to fit our project's requirements.



**Ozy:**
We used Github Copilot to help us with code snippets and explanations for certain programming concepts. We also used it to generate documentation and comments for our code. We ensured that all generated content was reviewed and modified as necessary to fit our project's requirements.


**Titus:**
We used Github Copilot to help us with code snippets and explanations for certain programming concepts. We also used it to generate documentation and comments for our code. We ensured that all generated content was reviewed and modified as necessary to fit our project's requirements.



We are aware of the potential dangers of using these tools and take full responsibility for any code, documents and other content produced during the group phase.