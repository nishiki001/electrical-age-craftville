# Guide to Electrical Age: Craftville Edition

The same texts are in the game: in the Electrical Age Guide, a book for Patchouli with circuits that run on its pages, and in JEI or HEI on the information page of each part.

## How to begin

Electricity here has a voltage (V) and a current (A). Four cables carry four voltages: 50, 200, 800 and 3200 V, green, blue, orange and red. A machine wants the voltage in its name. With less it works slowly, with much more it explodes.

A first set-up: a Wind Turbine or a Stone Heat Furnace with a 50V Turbine, Low Voltage Cable, a Cost Oriented Battery, and a 50V Macerator on the same line. To see what a cable carries, click it with a MultiMeter: it tells volts and amperes.

This item is one of the materials. Look up its uses to see where it goes.

*Silicon Plate, Alloy Plate, Tungsten Dust, Coal Plate, Silicon Dust, Alloy Dust, Cinnabar Dust, Cheap Chip, Advanced Chip, Dielectric, Mercury, Machine Block, Advanced Machine Block, Electrical Probe Chip, Thermal Probe Chip, Signal Antenna, Machine Booster, Wrench, Thermal Insulation, Casing, Electrical Motor, Basic Magnet, Advanced Electrical Motor, Advanced Magnet, Tungsten Ingot, Silicon Ingot, Alloy Ingot, Copper Cable, Iron Cable, Tungsten Cable*

## Power cables

Lie on floors, walls and ceilings, and join by themselves. Each has a voltage it bears and a current it bears. Too much voltage and it blows up at once; too much current and it gets hot, and melts after a while.

Power is volts times amperes, so ten times the voltage carries ten times the power through the same wire and loses far less. That is what DC-DC converters are for.

A brush colours a cable. Cables of different colours do not join.

*Low Voltage Cable, Medium Voltage Cable, High Voltage Cable, Very High Voltage Cable*

## Signal cable

Carries a thought, not power: 0 V is nothing, 5 V is everything, and all between counts. Sensors, chips, switches and controls speak it. It does not join a power cable: a relay or a probe stands between the two.

*Signal Cable*

## Thermal cable

Leads heat from a furnace to a turbine, and from a turbine to a dissipator. It loses some on the way, so keep it short.

*Copper Thermal Cable*

## Ground and Hub

The ground cable holds a wire at 0 V. Voltage is always counted from there. Most machines are grounded by themselves; batteries in a row need it at the negative end. The hub lets cables cross in one block without touching.

*Ground Cable, Hub*

## Sources

Any voltage you like, out of nothing. Only for creative mode, to try things out.

*Electrical Source, Signal Source*

## Batteries

Cable on both poles. A battery has a voltage that rises as it fills, so it takes power when the line is above it and gives when the line falls below: no switch needed.

It wears out faster the harder it works, and it gets hot when you draw too much. The names say what each kind is best at. The small ones go into chargers and electric tools.

*Portable Condensator, Portable Condensator Pack, Portable Battery, Portable Battery Pack, Cost Oriented Battery, Capacity Oriented Battery, Voltage Oriented Battery, Current Oriented Battery, Life Oriented Battery, Single-use Battery*

## Chargers and sockets

A charger fills batteries, flashlights, drills and scanners. A power socket gives out, on every side, the power of a Lamp Supply nearby that sends on the same channel and has the same voltage: a line without a cable, for the length of a house.

*Weak 50V Battery Charger, 50V Battery Charger, 200V Battery Charger, 50V Power Socket, 200V Power Socket*

## Heat furnaces and turbines

The furnace makes heat, the turbine turns a difference of temperature into power. Hot side to the furnace, the other side to a Thermal Dissipator.

The stone furnace needs a Combustion Chamber; more of them give more heat. An On/Off or Analogic Regulator in it holds a temperature; for the speed of a shaft take the PID Regulator. The fuel furnace burns heavy fuels and needs a fuel burner.

The turbine works best near the temperature and voltage in its tooltip. Too hot, and it blows up.

*On/Off Regulator, Analogic Regulator, Combustion Chamber, Small Fuel Burner, Medium Fuel Burner, Big Fuel Burner, Stone Heat Furnace, Fuel Heat Furnace, 50V Turbine, 200V Turbine*

## Cooling

Gives heat to the air. The passive one needs nothing, the active ones have a fan and take power. A machine that gets too hot wants one of these on a thermal cable.

*Small Passive Thermal Dissipator, Small Active Thermal Dissipator, 200V Active Thermal Dissipator*

## Thermal Heat Exchanger

Turns heat into steam and lava into heat. Thermal cable at the back, pipes anywhere else.

With water in it and a heat furnace behind it, it makes steam for a steam turbine. With lava in it, it is the source of heat itself, up to 600 °C, and nothing is left of the lava. A signal at the front slows it down; without a cable there it runs at full pace.

*Thermal Heat Exchanger*

## Sun, wind and water

Solar panels want the open sky. The fixed ones have a plus on one side and a minus on the other: if you read less than 0 V, that is the minus, and a Ground Cable belongs there. The rotating ones follow the sun with a Solar Tracker inside. The wind turbine wants height and free air around it, and the Anemometer tells you how much wind there is. It gives direct voltage that goes up and down with the wind, 59 V at most. Its rotor always faces the same way, and the Wrench turns the side for the cable. The water turbine stands where water flows past.

*Solar Tracker, Water Turbine, Small Solar Panel, Small Rotating Solar Panel, 2x3 Solar Panel, 2x3 Rotating Solar Panel, Wind Turbine*

## Fuel generator

Burns light fuels, such as BuildCraft's fuels or ethanol, straight into power. Fill it with a bucket or a pipe, then click it to start, and click again to stop. It gives up when the line pulls its voltage below half for a second.

Front and back are both its plus. Its minus is the ground, inside. So the end of your circuit goes to a Ground Cable, never back to the other side of the generator.

*50V Fuel Generator, 200V Fuel Generator*

## Shafts

Everything on one line of shafts turns together, at up to 250 rad/s. Parts join where their axles meet, and a Joint Hub joins four directions. Two parts at very different speeds must not touch: that ends in an explosion, so join them while they stand still, or use a clutch.

Click a part with an empty hand, and it tells its speed and what it waits for.

A generator gives direct current, and its voltage follows the speed: 200V Generator, 200 V at 200 rad/s. If its cable has more volts than that, it is a motor and turns the shaft.

The gas turbine needs that: it burns only above 159 rad/s. Put a 200V Fuel Generator on the cable of the 200V Generator, and after about 8 seconds the turbine catches. The steam turbine starts by itself, but wants 7200 mB of steam a second for it. Turned first, it runs on much less. Without a load it gets too fast and breaks.

The tachometer gives the speed as a signal, 5 V for 250 rad/s.

*50V Generator, 200V Generator, Steam Turbine, Gas Turbine, Simple Shaft, Joint Hub, Tachometer*

## The large machines

The big brothers of the shaft machines, eight times as strong. The Reinforced Shaft, the cowling, the winding and the blades are only what they are made of; on the line you still use simple shafts, which bear any strength. Only speed is limited: 250 rad/s for everything.

Each needs a room three wide, three high and three deep, and its axle comes out on the left and right, one block above the floor. Steam or fuel goes into a pipe at any part of the body.

The cable goes to the block at the very middle of the bottom: lay it under the body from the front or the back. That is where the generator gives its 3200 V, and where a turbine takes the signal that throttles it.

Have Very High Voltage Cable and a grid ready for the generator. A turbine or motor on the other end of the axle has to turn it.

*Motor Cowling, Reinforced Shaft, Heavy Winding, Turbine Blade Set, Large Steam Turbine, Large Gas Turbine, Large Generator, Large Flywheel*

## Flywheel

Heavy iron on the shaft. It takes up speed slowly and gives it back slowly, so a turbine runs evenly and a short gap in the steam goes unnoticed.

*Flywheel*

## Motors on a shaft

The Shaft Motor turns 800 V into motion, and starts gently.

The Radial Motor burns wood gas, ethanol and the light and gaseous fuels of BuildCraft. Its cylinders fill three by three blocks behind the axle and reach one block below it, so put it on a post one block high. The pipe goes to the red box, at one of its two lower blocks. A bucket works anywhere. It starts by itself, and without a load it gets too fast after about ten seconds and breaks. A signal at its foot throttles it. A tachometer, a PID Regulator and a Signal Trimmer make a governor out of that: the guide book shows how.

The Crank Shaft is turned by hand, by clicking it again and again: enough to start a small line and to try things out. No other shaft can be turned by hand.

*Shaft Motor, Radial Motor, Crank Shaft*

## Clutches

A clutch joins two shafts as hard as its signal says: 0 V lets go, 5 V grips. It needs a plate, and plates wear while they slip. Iron grips least and lasts longest. Copper and gold hold about twice as hard, lead holds hardest and is gone soonest. Coal lets go early and bursts when the two sides differ too much. A Clutch Pin makes the grip final once both sides turn alike.

A Fixed Shaft never turns. Behind a clutch it is a brake.

*Iron Clutch Plate, Gold Clutch Plate, Copper Clutch Plate, Lead Clutch Plate, Coal Clutch Plate, Clutch Pin, Clutch, Fixed Shaft*

## Rolling Shaft Machine

A plate machine without a cable: it takes its work out of the shaft. The faster and heavier the line, the quicker the plates.

*Rolling Shaft Machine*

## Machines

Cable to the left or right side, items in from above and out below. The 200 V kinds are several times faster. Click the window's arrow in the recipe viewer to see everything they make.

An electrical furnace needs a Heating Corp inside, one for the voltage you give it: the 200V Tungsten one is for the blue cable. A Machine Booster makes the others quicker and hungrier.

*Small 50V Copper Heating Corp, 50V Copper Heating Corp, Small 200V Copper Heating Corp, 200V Copper Heating Corp, Small 50V Iron Heating Corp, 50V Iron Heating Corp, Small 200V Iron Heating Corp, 200V Iron Heating Corp, Small 50V Tungsten Heating Corp, 50V Tungsten Heating Corp, Small 200V Tungsten Heating Corp, 200V Tungsten Heating Corp, Electrical Furnace, 50V Macerator, 200V Macerator, 50V Compressor, 200V Compressor, 50V Magnetizer, 200V Magnetizer, 50V Plate Machine, 200V Plate Machine*

## Arc Furnace

800 V and 10 kW through a lightning between graphite rods. It gets three ingots out of tungsten ore, where a macerator gets two and any furnace or kiln one, three mercury out of cinnabar, and more silicon out of sand.

Graphite comes out of the compressor, from coal plates. Four rods pressed again make a diamond.

*Graphite Rod, 2x Graphite Rods, 3x Graphite Rods, 4x Graphite Rods, Synthetic Diamond, Arc Furnace*

## Converters

Turns one voltage into another. Put cable into both windings and a core between them: the voltages stand to each other as the numbers of cables. A better core wastes less.

The variable one shifts that with a signal at the front: 2.5 V leaves it as wound, 5 V makes four times as much of it, 0 V a quarter.

*Cheap Ferromagnetic Core, Average Ferromagnetic Core, Optimal Ferromagnetic Core, DC-DC Converter, Variable DC-DC Converter*

## Volts into EU

Volts in at the front, IndustrialCraft's EU out at the back. One EU is three joules. It only goes this way. The window sets how much it takes.

*50V to EU Converter, 200V to EU Converter, 800V to EU Converter*

## The grid

Wires in the air, for long ways. Stand poles apart, click one with High Voltage Cable in hand and then the other. A Grid Transformer or a pole with a converter brings the voltage down at the end.

A Downlink is where the wires meet the ground: hang a wire from a pole on it, and join your cable at its foot.

The Grid Switch parts a line. Its motor wants 50 V, and a signal of 5 V opens it. Without power it stays as it is.

*Downlink, Grid Transformer, Grid Switch, Utility Pole, Utility Pole w/DC-DC Converter*

## Resistors and coils

The bare parts of electronics. Resistors turn current into heat, a rheostat's value follows a signal, a thermistor's the temperature. Capacitors smooth a voltage, coils smooth a current, and diodes let it through one way. Empty, a coil lets nothing through and a capacitor does nothing. What you put in the window sets the value: coal dust in a resistor, redstone and dielectric in a capacitor, copper cable and a core in a coil.

You can build your own converters. The world counts in steps of a twentieth of a second, so they switch a few times a second instead of thousands, and want large coils and capacitors.

Boost, 50 V in and about 100 V out: source, Power Inductor (13 cables, Optimal Core: 10 H), then a cable. From that cable a Medium Voltage Relay leads to the ground, and a 10A Diode leads on to the output. At the output a Power Capacitor (7 redstone, 4 dielectric) to the ground, and what you want to feed. An Oscillator Chip with 4 V at its input drives the relay.

Buck, about 25 V out: the relay stands between source and cable, the diode leads from the ground to the cable, and the inductor from the cable to the output.

The voltage follows how long the relay is closed. Never switch a boost converter without a load: its voltage climbs until something bursts.

*Resistor, 10A Diode, 25A Diode, Signal Diode, Signal 20H Inductor, Power Capacitor, Power Inductor, Rheostat, Thermistor, Large Rheostat*

## Protection

A breaker opens when the voltage leaves the limits you set, or when the cable gets too hot. A fuse burns through instead, and wants a new one. Either is cheaper than what stands behind it.

*Overvoltage Protection, Overheating Protection, Lead Fuse for low voltage cables, Lead Fuse for medium voltage cables, Lead Fuse for high voltage cables, Lead Fuse for very high voltage cables, Blown Lead Fuse, Electrical Breaker, Electrical Fuse Holder*

## Switches and relays

A switch is for hands, a relay for signals. Take the one that bears your voltage. A relay's window chooses whether it rests open or closed.

*Low Voltage Relay, Medium Voltage Relay, High Voltage Relay, Very High Voltage Relay, Signal Relay, Very High Voltage Switch, High Voltage Switch, Low Voltage Switch, Medium Voltage Switch*

## Meters in the hand

Click a cable or a machine. MultiMeter: volts and amperes. Thermometer: degrees. AllMeter: both. Wireless Analyser: who sends here, and how strong.

*MultiMeter, Thermometer, AllMeter, Wireless Analyser*

## Probes and displays

A Voltage Probe has the cable at its back and gives its voltage as a signal at the front. An Electrical Probe goes into the line, left to right, and reads amperes and watts as well. Both want a cable of the same kind in their slot, or they do not join. In their window you say which value 5 V stands for.

Signal Cable leads on to the back of a display. Tell a data logger the same highest value as the probe, and it shows real volts.

A vuMeter shows a signal as a needle or a light, a display as a number, a nixie tube as one glowing digit, and a data logger draws a curve and prints it on paper, for an item frame.

An energy meter counts what goes through it, and can cut the line when the credit is used up. Watches want a battery.

*Data Logger, Modern Data Logger, Industrial Data Logger, Energy Meter, Advanced Energy Meter, Electrical Probe, Voltage Probe, Thermal Probe, Temperature Probe, Analog vuMeter, LED vuMeter, Multicolor LED vuMeter, Analog Watch, Digital Watch, Digital Display, Nixie Tube, Data Logger Print*

## Sensors

Each turns something in the world into a signal of 0 to 5 V: daylight, light, rain, wind, warmth, moisture, mobs, fire. The scanner looks into the chest or machine in front of it and tells how full it is.

*Electrical Weather Sensor, Electrical Anemometer Sensor, Electrical Light Sensor, Electrical Fire Detector, Electrical Entity Sensor, Electrical Daylight Sensor, Humidity Sensor, Thermometer Sensor, Scanner*

## Alarms

Noise when a signal comes, or when something burns.

*Nuclear Alarm, Standard Alarm, Electrical Fire Buzzer*

## Lamps

A socket needs a bulb of the right voltage, and cable in the second slot. Then either a line to it, or a name in its window: a Lamp Supply lights every lamp nearby that carries the same name, without wires.

Incandescent bulbs are cheap, economic ones save, LEDs last. Emergency lamps have a battery and light up when the power fails. Sockets with a range throw their light forward.

*Small 50V Incandescent Light Bulb, 50V Incandescent Light Bulb, 200V Incandescent Light Bulb, Small 50V Carbon Incandescent Light Bulb, 50V Carbon Incandescent Light Bulb, Small 50V Economic Light Bulb, 50V Economic Light Bulb, 200V Economic Light Bulb, 50V LED Bulb, 200V LED Bulb, 50V Halogen Light Bulb, 200V Halogen Light Bulb, Lamp Socket A, Lamp Socket B Projector, Robust Lamp Socket, Flat Lamp Socket, Simple Lamp Socket, Fluorescent Lamp Socket, Street Light, Sconce Lamp Socket, Suspended Lamp Socket, Long Suspended Lamp Socket, 50V Emergency Lamp, 200V Emergency Lamp, Lamp Supply*

## Farming Lamps

A bulb for a socket. Plants under it grow faster, day and night, as far as its light reaches.

*50V Farming Lamp, 200V Farming Lamp*

## Floodlights

Two halogen or LED bulbs, and a beam that lights a whole yard. Cable at the back. Click it with a wrench to turn it, or set it in its window. The motorized one follows signals: from the sides it turns and tilts, from the front the beam opens.

*50V Floodlight, 200V Motorized Floodlight*

## Lights without cables

These have no wire. A Lamp Supply with 200 V nearby lights them, on the channel "xmas" for the tree, the candle and the strings, and "light" for the wall lamp.

*Christmas Tree, Holiday Candle, String Lights, Wall Street Light*

## Switches for signals

A trimmer gives any signal between 0 and 5 V, a switch gives one or the other, a button gives it for a moment. The wireless ones send it on a channel.

*Signal Trimmer, Signal Switch, Signal Button, Wireless Button, Wireless Switch*

## Wireless signals

A transmitter sends a signal under a name, every receiver with that name gets it, and repeaters carry it further. Walls weaken it.

Antennas send power itself: transmitter and receiver face each other, with nothing between them. What the receiver takes is set by a signal.

*Wireless Signal Receiver, Wireless Signal Transmitter, Wireless Signal Repeater, Low Power Transmitter Antenna, Low Power Receiver Antenna, Medium Power Transmitter Antenna, Medium Power Receiver Antenna, High Power Transmitter Antenna, High Power Receiver Antenna*

## Redstone

Redstone strength 0 to 15 becomes 0 to 5 V, and back.

*Redstone-to-Voltage Converter, Voltage-to-Redstone Converter*

## Logic chips

A signal above 2.5 V counts as yes. Inputs come from the sides, the answer leaves at the front. PAL is a table you fill in yourself; flip flops remember; the oscillator beats, faster with more volts at its back, which a Signal Trimmer gives; the timer holds a signal for a time you set. 

*NOT Chip, AND Chip, NAND Chip, OR Chip, NOR Chip, XOR Chip, XNOR Chip, PAL Chip, Schmitt Trigger Chip, D Flip Flop Chip, Oscillator Chip, JK Flip Flop Chip, Electrical Timer*

## Signal Processor

Type a formula. A, B and C are the three inputs, the output is what comes of it: A*0.5+B, if(A>B,1,0), and so on. It eats redstone, more for longer formulas.

*Signal Processor*

## Analog chips

They work with every voltage between 0 and 5, not just yes and no. The PID regulator is the one to know: give it the value you want at its back and the value you have at its right side, and its front moves a valve, a burner or a motor until the two agree. Raise Kp until it reacts, add Ki until it arrives, and Kd if it swings.

The op-amp compares, the summing unit adds, the low-pass filter calms, sample and hold remembers.

*OpAmp, PID Regulator, Voltage controlled sawtooth oscillator, Voltage controlled sine oscillator, Amplifier, Voltage controlled amplifier, Configurable summing unit, Sample and hold, Lowpass filter*

## Auto Miner

Needs a drill, an ore scanner and mining pipe. It drills straight down and pulls in the ores around, wider the deeper it gets. Put a chest beside it.

*Cheap Electrical Drill, Average Electrical Drill, Fast Electrical Drill, Turbo Electrical Drill, Ore Scanner, Mining Pipe, Auto Miner*

## Tools in the hand

Fill them in a battery charger. The flashlights have a narrow and a wide beam. The X-ray scanner shows ores through stone.

*Portable Electrical Mining Drill, Portable Electrical Axe, Small Flashlight, Improved Flashlight, X-Ray Scanner*

## Egg Incubator

Eggs in, chickens out. Every egg.

*50V Egg Incubator*

## Defence Turret

A laser that looks for targets. Filters tell it whom to shoot, or whom to spare. It draws a lot when it fires, so give it a battery or a thick cable.

*Player Filter, Monster Filter, 800V Defence Turret*

## Transporter

Two of these, each with a name and a great deal of power, send what stands in one into the other.

*Experimental Transporter*

## Brushes

Paint a cable. Cables of different colours do not touch, so two lines can lie side by side.

*Black Brush, Red Brush, Green Brush, Brown Brush, Blue Brush, Purple Brush, Cyan Brush, Silver Brush, Gray Brush, Pink Brush, Lime Brush, Yellow Brush, Light Blue Brush, Magenta Brush, Orange Brush, White Brush*

## Modbus

Lets a program outside the game read and set signals, over the Modbus protocol. It is off unless the configuration switches it on.

**

## Tutorial Sign

Shows its text on the screen of whoever comes near. For map makers.

*Tutorial Sign*
