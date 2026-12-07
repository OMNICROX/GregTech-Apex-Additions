---
navigation:
  title: "Hostile Neural Networks"
  parent: automation/automation-index.md
  position: 20
  icon: hostilenetworks:sim_chamber
---

# Hostile Neural Networks

* **Data models** are attuned per dimension: Apex's blank models (Overworld, Nether, End, Twilight, Undergarden,
  Boss, Master) replace HNN's single blank model, so you train models for the mobs of the world you visit.
* The **Simulation Chamber** (MV) trains models and makes **predictions**; it uses an eighth of HNN's usual power.
* Put a **prediction** in a GregTech **Extractor** with a **Programmed Circuit**: circuit 1 gives the first drop the model lists, circuit 2 the second, and so on (MV, 4 s; JEI shows one recipe per drop, and the prediction's tooltip says how many there are). A **Large Extractor** also takes circuit 32: every drop at once from one prediction. The Loot Fabricator is removed.
* A trained model also works in the [Extreme Entity Crusher](../multiblocks/extreme_entity_crusher.md): its tier adds bonus loot rolls.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="2E406919BDB43999">Hostile Neural Networks</QuestLink> (Kill All the Things)
* <QuestLink id="65469A19D67171D4">Simulation Chamber</QuestLink> (Kill All the Things)
