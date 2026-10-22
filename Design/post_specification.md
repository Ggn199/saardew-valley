

### **New Scenario for UML Sequence Diagram**

A new, third scenario has been added to the requirements for the UML sequence diagrams. This scenario involves handling a single simulation tick, from the start of tick 44 (yeartick = 8), and includes a specific map layout (detailed in the new Figure 10 in the appendix), initial soil moisture and harvest estimates, the presence of clouds, and the occurrence of two incidents: an `ANIMAL_ATTACK` and a `BEE_HAPPY` incident.

### **Updates to Game Mechanics and Elements**

#### **New Tile Category: Forest**
*   A new `FOREST` tile category has been introduced. These tiles are where forests grow and are the origin point for the new `ANIMAL_ATTACK` incident.
*   `FOREST` tiles can be either square or octagonal.
*   They can adjoin any other tile type except for `VILLAGE` tiles.

#### **New Farm Property: Sowing Plans**
*   Farms now have a new property called `sowingPlans`. This is a list of plans that dictate when and what a farm should sow.
*   Each sowing plan includes a unique ID, the tick from which it becomes active, the type of plant to be sown, and the target location (either as a list of specific fields or a central tile with a radius).

#### **Changes to Sowing Mechanics**
*   The prioritization of farm actions has been fundamentally changed. The highest priority for a farm is now to **fulfill its active sowing plans**. Previously, the priority was to sow plants in any possible field tile.
*   Sowing can now only be performed if it is triggered by an active `sowingPlan`.
*   The action of Sowing can only be continued on other tiles if it is for the same sowing plan.

#### **New Incident Type: Animal Attack**
*   A new incident, `ANIMAL_ATTACK`, has been added to the simulation.
*   This incident originates from `FOREST` tiles and affects adjacent `FIELD` and `PLANTATION` tiles for a single tick.
*   **Effects of an Animal Attack:**
    *   The harvest on `FIELD` tiles is reduced by half.
    *   The harvest of `GRAPES` is also reduced by half.
    *   On other plantation trees (apple, almond, cherry), the need for `MOWING` is reset for the current and next tick, and 10% of the fruit harvest is lost.

#### **Updated Machine Behavior and Restrictions**
*   **Movement Restrictions:** New constraints have been placed on the movement of farm machines:
    *   Machines are no longer able to traverse `FOREST` tiles.
    *   Machines carrying a harvest cannot move through `VILLAGE` tiles.
    *   A machine belonging to one farm cannot cross over `FARMSTEAD`, `FIELD`, or `PLANTATION` tiles owned by another farm.
*   **Returning to a Shed:** The logic for returning to a shed has been updated. If a machine cannot return to its last exited shed (for instance, due to the new movement restrictions), it will attempt to find an alternative reachable shed belonging to the same farm. If no shed is reachable, the machine will remain on its current tile and will not perform any further actions in the simulation.

#### **Changes to Existing Game Elements**
*   **`possiblePlants` Property for FIELD tiles:** A new accessory property, `possiblePlants`, has been added for `FIELD` tiles. This property specifies which types of plants are allowed to be grown on that specific tile.
*   **Organic Farming Introduction:** The introduction in section 2.1 has been expanded to include more details about organic farming, such as the practice of crop rotation and the omission of synthetic fertilizers.
*   **`Bee Happy` Incident:** It has been clarified that multiple `Bee Happy` incidents can occur within the same tick and during a plant's blooming phase.
*   **`Broken Machine` Incident:** The duration of a `Broken Machine` incident now starts from the *next* tick. For example, a duration of 1 means the machine is unavailable in the next tick but can be used again in the tick that follows.
*   **Harvest Estimate Calculation:** A new rule has been added for the start of the simulation: the initial harvest estimate for plantation plants must account for any penalties from late harvesting that would have occurred in ticks prior to the simulation's start.

### **Logging and Appendix Updates**

#### **New and Modified Log Messages**
To reflect the new mechanics, the following changes have been made to the simulation's logging requirements:
*   A new `DEBUG` log has been added to report the active sowing plans a farm has for the current tick.
*   The `[IMPORTANT] Farm Sowing` log message has been updated to include the ID of the `sowingPlan` that triggered the sowing action.
*   A new `[IMPORTANT]` log message is now required for when a machine has finished its tasks but has failed to return to a shed.
*   The definition of "affected tiles" for the general incident log has been updated to include the new `ANIMAL_ATTACK` incident.

#### **New Appendix Content**
*   The appendix has been updated with a new map, **Figure 10**, which is to be used for the new third UML sequence diagram scenario. This map includes the newly introduced `FOREST` and `VILLAGE` tile types. The previous map for the second scenario has been re-labeled as **Figure 9**.