# Implementation Plan

## Responsibilities

The following table summarizes the primary responsibilities for each team member. The "Responsible" column denotes the lead for a component group, while the "Implementation" column details the specific coding tasks assigned to that person, aligning directly with the timeline.

| Responsible | Implementation                                                                                            | Tests                                                                                      |
|-------------|-----------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------|
| Oguzhan     | Parsers (Parser, MapParser), Core Simulation (Simulation, Main)                                           | IncidentHandler, Farm, Machine, Farm Logic (FarmHandler )                                  |
| Gagandeep   | Logger, Cloud, Handlers(EnvironmentHandler, CloudHandler), Incident(CloudCreation)                        | FarmParser implementation, incidents( CityExpansion)                                       |
| Anh         | Tile, TileMap, Plant, FarmParser implementation , IncidentHandler                                         | Cloud, Handlers(CloudHandler, MachineController), Incident(CloudCreation, BrokenMachine)   |
| Stefaniia   | FarmHandler, ScenarioParser implementation,  AnimalAttack                                                 | Incident implementations (Drought), SimulationData, HarvestCalculator , CloudHandler       |
| Florian     | Farm, Machine, HarvestCalculator  , Incident implementations (CityExpansion, BrokenMachine, AnimalAttack) | Parsers (Parser, MapParser), Simulation, Logger, IncidentHandler, EnvironmentHandler , CloudCreation |
| Titus       | Machine controller , IncidentHandler, Incident implementations (Drought, BeeHappy), SimulationData        | ScenarioParser implementation, Tile, TileMap, Plant ,FarmHandler  ,EnvironmentHandler      |



---

## Timeline

This section should outline a rough timeline for the implementation phase, specifying the planned activities for each day. You may also group several days together if appropriate (e.g., Days 1-3).

- **Day 1-3:**
    - {Oguzhan, Stefaniia, Anh} :  implementing parsing
    - {Gagandeep, Florian, Titus} : testing for parsers , declaration of Data classes

- **Day 4-5:**
    - Oghuzan: finishing cross-validation
    - Gagandeep : Cloud Handler and Logger
    - Titus: Machine Controller
    - Florian: Testing Parsers,Cloud Handler
    - Stefaniia :Testing Parsers,  Machine controller
    - Anh: Testing Machine controller , Cloud Handler

- **Day 6-7**
- Gagandeep: EnvironmentHandler
- Stefaniia: FarmHandler
- Ahn : IncidentHandler
- Oghuzan : Testing IncidentHandler, FarmHandler
- Titus : Testing EnvironmentHandler and FarmHandler
- Florian : Testing EnvironmentHandler and IncidentHandler

- **Day 8:**
- Gagandeep : CloudCreation , Test CityExpansion
- Florian : CityExpansion ,Test CloudCreation
- Stefaniia: AnimalAttack , Test Drought
- Titus : Drought , AnimalAttack
- Oghuzan : Bee Happy , Test BrokenMachine
- Ahn : Implement Simulator , BrokenMachine, Test BeeHappy

- **Day 9-10:**  
  Integration Testing and Finishing up
---

Our goal was to distribute the different types of tasks (implementation and testing) fairly
## Usage of Generative AI

Choose the correct option that applies to each individual student:

- **Oguzhan: Copilot for code completeion**
- **Gagandeep: Chatgpt to have comprehensive test cases**
- **Anh: Copilot for coding completion**
- **Florian: No usage of Ai Tools**
- **Titus: Notebooklm, Chatgpt  for research  Chatgpt**
- **Stefania: Chatgpt in cases she gets stuck e.g. Debugging**


We are aware of the potential dangers of using these tools and will take full responsibility for any code, documents and other content produced during the group phase.