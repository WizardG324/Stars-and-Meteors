---
navigation:
  title: Overcharge
  icon: sam:dense_reflecting_lens
  position: 10
item_ids:
  - sam:starlight_altar
  - sam:dense_reflecting_lens
  - sam:unfired_reflection_lens
---

# Overcharge

A <ItemLink id="sam:starlight_altar" optional /> holds at most **1000** charge. Four lenses around it collect starlight past that
point as **overcharge**, which the biggest infusions need: the <ItemLink id="sam:laserblade" optional /> costs 1100 and the
<ItemLink id="sam:meteor_tablet" optional /> 1400.

<GameScene zoom="3" interactive={true}>
  <Block id="sam:starlight_altar" x="3" y="0" z="3" />

  <Block id="sam:mana_stone_pillar" x="0" y="0" z="0" p:axis="y" p:top="true" p:bottom="false" />
  <Block id="sam:mana_stone_pillar" x="0" y="1" z="0" p:axis="y" p:top="false" p:bottom="true" />
  <Block id="sam:dense_reflecting_lens" x="0" y="2" z="0" p:aim="north_west" />

  <Block id="sam:mana_stone_pillar" x="6" y="0" z="0" p:axis="y" p:top="true" p:bottom="false" />
  <Block id="sam:mana_stone_pillar" x="6" y="1" z="0" p:axis="y" p:top="false" p:bottom="true" />
  <Block id="sam:dense_reflecting_lens" x="6" y="2" z="0" p:aim="north_east" />

  <Block id="sam:mana_stone_pillar" x="0" y="0" z="6" p:axis="y" p:top="true" p:bottom="false" />
  <Block id="sam:mana_stone_pillar" x="0" y="1" z="6" p:axis="y" p:top="false" p:bottom="true" />
  <Block id="sam:dense_reflecting_lens" x="0" y="2" z="6" p:aim="south_west" />

  <Block id="sam:mana_stone_pillar" x="6" y="0" z="6" p:axis="y" p:top="true" p:bottom="false" />
  <Block id="sam:mana_stone_pillar" x="6" y="1" z="6" p:axis="y" p:top="false" p:bottom="true" />
  <Block id="sam:dense_reflecting_lens" x="6" y="2" z="6" p:aim="south_east" />

  <BlockAnnotation x="6" y="2" z="6" color="#ffd84a">3 blocks out on both axes, 2 blocks up, on two Mana Stone Pillars</BlockAnnotation>
  <IsometricCamera yaw="200" pitch="30" />
</GameScene>

## Setting up the lenses

A lens only counts when all of these hold:

* It sits on a **diagonal corner of the altar: 3 blocks out on both axes**, so there are four spots in total.
* It is **2 blocks above the altar's level**, on top of **two stacked <ItemLink id="sam:mana_stone_pillar" optional /> blocks**.
* It has **open sky** above it.

You don't need to turn the lenses: a working lens tilts to face the altar on its own, and while it's charging the altar, a
beam of starlight runs from it into the altar. A lens that stays upright is not counted, check its spot, the pillars, or anything in between.

## What the lenses do

* Each working lens adds **20%** to the altar's charge rate.
* Once charge is full, every lens fills overcharge at a quarter of the charge rate per second (at least 1).
* Overcharge stops at a cap that grows with each lens: **125 / 275 / 455 / 671** for 1 / 2 / 3 / 4 lenses.
* The moon scales that cap in fifths: all of it at a full moon, 4/5 when gibbous, 3/5 at a half moon, 2/5 on a
  crescent and 1/5 at a new moon.
* Rain at the altar halves the cap and a thunderstorm stops overcharge entirely. If the cap drops below what is
  stored, the extra drains away.
* At dawn overcharge fades with the charge, but faster (40 per second), and it is gone after 7 AM.

Infusions spend overcharge first, then charge. A recipe can start once charge and overcharge together cover its cost.
With all four lenses the Meteor Tablet's 400 overcharge fits under any moon from half to full.

## Making the lenses

The pillars come from <ItemLink id="sam:mana_stone_bricks" optional /> at a crafting table, or from mana stone or its bricks
at a stonecutter:

<Row>
  <RecipesFor id="sam:mana_stone_pillar" />
</Row>

The lens starts at the altar as an unfired lens, then goes into a blast furnace:

<Row>
  <RecipeFor id="sam:unfired_reflection_lens" />
  <RecipeFor id="sam:dense_reflecting_lens" />
</Row>
