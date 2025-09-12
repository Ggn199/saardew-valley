# Implementation Plan

## Responsibilities

The following table summarizes the primary responsibilities for each team member. The "Responsible" column denotes the lead for a component group, while the "Implementation" column details the specific coding tasks assigned to that person, aligning directly with the timeline.

| Responsible | Implementation                                                                       | Tests                                                                                                |
|-------------|--------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| Oguzhan     | Project skeleton; Parser & MapParser (TileMap first); FarmHandler; MachineController | EnvironmentHandler (sunlight/moisture scenarios); FarmHandler integration; bug fixing; system tests  |
| Gagandeep   | Data classes (Farm, SowingPlan, Machine, Cloud); EnvironmentHandler                  | Parser test suite (unbiased); FarmHandler; integration & system tests; bug-fix verification          |
| Anh         | ScenarioParser; cross-validation module; IncidentHandler (with Stefaniia)            | CloudHandler (moveClouds/moveCloudTo/mergeClouds); FarmHandler & MachineController; system tests     |
| Stefaniia   | FarmParser (full functions); IncidentHandler (with Anh)                              | Data-class review & tests (Farm, SowingPlan, Machine); handlers integration tests; system tests      |
| Florian     | CloudHandler (critical logic); Logger; HarvestCalculator                             | Parser testing; FarmHandler testing; regression/bug-fix tests; system tests                          |
| Titus       | Project skeleton; Parser & MapParser (TileMap); Plantable & Plants domain            | FarmHandler & MachineController; farm-phase actions; incidents integration; bug triage; system tests |



---

## Timeline

This section should outline a rough timeline for the implementation phase, specifying the planned activities for each day. You may also group several days together if appropriate (e.g., Days 1-3).
    

- **Day 1-2:**
    - Oguzhan, Titus : Building a skeleton for the project on the first day 
  and make sure every team member is able to build the project. And start building Parser, MapParser. 
  (start with the TileMap, because it is needed for other parsers.)
    - Stefaniia : Working on the functions that the FarmParser has. (largest parser)
    - Anh : Working on the ScenarioParser functions and the cross validation function details.
  
    - Gagandeep, Florian : these members will be isolated from the implementation of the parser,
  to ensure unbiased approach to testing for all parsers.

- **Day 3-4:**
    - Oguzhan: Works on the fixes after the report from the testing team. If no issues in the testing then
    starts with the FarmHandler, MachineController.
    - Gagandeep : Builds the data classes like Farm, SowingPlan, Machine, Cloud.
  Implements the logic of EnvironmentHandler. 
    - Florian: Builds CloudHandler, which hold critical logic. Builds Logger, HarvestCalculator.
  
    - Titus: Create everything about Plantable, Plants. Starts testing the FarmHandler, MachineController, all the farmPhase actions.
    - Stefaniia : Does a code review of data classes, testing the objects Farm, SowingPlan, Machine. 
  Makes sure it correlates to the specification.
    - Anh: Tests CloudHandler, especially for its capability in functions moveClouds, moveCloudTo, mergeClouds.
  Also helps testing the FarmHandler, MachineController, all the farmPhase actions.
  
- **Day 5-6**

  - Stefaniia, Ahn: IncidentHandler logic will be implemented. Considering all the execute functions every incident class has.
  - Titus: Already has the testing report from earlier days, does a code review and track for bugs. 
  Helps with any code that has issues, or anything that could not be done in time.

  - Gagandeep : Testing HarvestCalculator and FarmHandler.
  - Florian : Testing FarmHandler should continue at this point since it has a severe logic.
  - Oguzhan : Testing Environment Handler, Tests also Environment Handler, if it sets the sunlight and reduces moisture correctly, thinking of different scenarios.
  Helps testing the FarmHandler, with integration tests.


- **Day 7-8:**
  - Oguzhan : Locating and fixing Bugs. Helps with testing.
  - Florian : Locating and fixing Bugs. Helps with testing.
  - GaganDeep: Fixing Bugs. Helps with testing.
  - Titus : Testing Incidents, integration tests.
  - Stefaniia : Testing Handlers, integration tests.
  - Ahn : Starts with system tests using the scenarios we have created as a team.

- **Day 9-10:**  
  - All members, fixing bugs, system testing. Finishing up.
---

Our goal was to distribute the different types of tasks (implementation and testing) fairly
## Usage of Generative AI

Choose the correct option that applies to each individual student:

- **Oguzhan: Copilot for code completion**
- **Gagandeep: Chatgpt to have comprehensive test cases**
- **Anh: Copilot for coding completion**
- **Florian: No usage of Ai Tools**
- **Titus: Notebooklm, Chatgpt for research purposes and specification details**
- **Stefania: Chatgpt for high level suggestions. e.g. Debugging**


We are aware of the potential dangers of using these tools and will take full responsibility for any code, documents and other content produced during the group phase.