# Electrical Age: Craftville Edition

Electrical Age simulates real electricity in Minecraft: voltages, currents, cables that heat up, transformers, turbines on
shafts, wireless signals and logic chips.

This is a fork of [Electrical Age: Re-Wired](https://github.com/brambora69123/electrical-age-rewired), the 1.12.2 port of the
original [Electrical Age](https://github.com/Electrical-Age/ElectricalAge). It was made for the Craftville modpack.

Re-Wired carries on the unfinished 1.12.2 branch that the original team left in 2019, and this fork carries on Re-Wired. Most of what is
new here was brought over from the original 1.7.10 mod.

## Please adopt it

The original team has an [alpha for Minecraft 26.3](https://github.com/Electrical-Age/ElectricalAge). If you would still like to see
Electrical Age maintained on 1.12.2, we would greatly appreciate your help: fork this mod and work on it, alone or as a group. Nobody has
to ask first. The licence at the end of this page is the only condition.

We will probably not have the time to keep it in step with the 1.7.10 mod ourselves. Our first concern is that it works in Craftville.

## Problems and pull requests

- A problem with this fork: [tell us](https://github.com/nishiki001/electrical-age-craftville/issues), also when you play without Craftville.
- A problem with Re-Wired itself: [tell Re-Wired](https://github.com/brambora69123/electrical-age-rewired/issues).
- Pull requests are welcome, and we will do our best to review them.

## What is different

- Everything can be crafted again: 310 recipes, most of them those of the 1.7.10 mod, and the four machines have their own.
- The converters feed IC2 (Classic) cables again.
- It runs on dedicated servers.
- The guide is in the game. With Patchouli there is a book, made of a book and a copper cable: it starts from nothing, and
  twelve circuits and four shafts run on its pages, from a lamp to an inverter and a governor, with live curves and switches to click. Without it, look up
  any part in JEI or HEI and open its information page. The same texts are in [GUIDE.md](GUIDE.md).
- What the port had left behind in 1.7.10 is here again: shaft and radial motors, clutches, crank and fixed shafts, the rolling shaft
  machine, large turbines, generator and flywheel, the arc furnace, floodlights, festive and wall lamps, the heat exchanger, the variable
  DC-DC converter, the grid switch, digital displays, nixie tubes, humidity and temperature sensors, halogen bulbs and the turbo drill.
- Fuel generators know their load when there is a diode in it, and only a line that pulls them down for a whole second stops them.
- Fuel generators can be filled and started again, power sockets give power, farming lamps make plants grow, and lamps with a range throw their light.
- Parts that were missing are back: the medium and high power antennas, daylight sensor, fire buzzer, scanner, LED meter, wrench,
  machine blocks and more.
- Generators on a shaft give their full power again. The port had left them with a twentieth of it.
- A generator on a shaft is a real motor again when its cable has more volts than it makes, so it can start a gas turbine. It draws at most half
  of its nominal power for that.
- What breaks says what it was and why, in the chat of the players near it. A new part on a shaft no longer bears any speed until the world is loaded again.
- An empty hand on a part of a shaft tells its speed and what it waits for.
- The gas turbine burns thin fuels faster instead of giving less power. Fuels of BuildCraft 8 and Forestry work, and so does IC2 Classic's wood gas.
- Every item has a picture. The test mod looks for missing ones.
- Ores can be placed in any world and rock: see `tungstenVeins` and `cinnabarVeins` in the configuration.
- Copper, lead, iron, gold and coal materials, copper tools and rubber are gone, because other mods have them. Recipes use the ore dictionary.
- Machines with a tank take pipes at every block of a large body, and a bucket or can by hand. The radial motor has an inlet, the red box.
- Large machines no longer overwrite the blocks around them. They say so when there is no room.
- Diodes, switches and capacitors work well enough to build boost and buck converters of your own. The guide has the parts and values, and the test mod runs both.
- The data logger prints again, the resistors have their old values, and the crank shaft has a crank.
- The Replicator, a monster that ate cables in thunderstorms, is gone.
- It never calls home: the usage statistics and the version check are gone.
- JEI and HEI show what the machines make.

## Building and testing

`tools/book.py` writes the guide book and GUIDE.md. The lessons are in it, the circuits are in `circuits.json`, the shafts in
`shafts.json`, and the pages about parts in `guide.json`. The test mod builds the circuits and shafts of the book and compares them with what it shows.

`./gradlew build` makes the mod. `./gradlew reobfGametestJar` makes a test mod: put both on a server and start it. It builds and uses
every part, writes the results to the log and stops. Start the server with `-Deln.test=build` and then, on the same world, with `-Deln.test=reload` to see that everything survives a restart.

## Credits and licence

By the Electrical Age team (Dolu1990, lambdaShade, cm0x4D, metc, Baughn and many others) and the Re-Wired team (brambora69123).
The code is under the LGPL 3.0. All 3D models and most textures belong to the Electrical Age team and are
under CC BY-NC-SA 3.0, which does not allow commercial use. A few pictures are by others or in the public domain:
[LICENSE.md](LICENSE.md) names them. Because of this licence, we earn nothing from this mod.
