#!/usr/bin/env python3
"""Writes the guide book for Patchouli and GUIDE.md: the lessons from here, the chapters about parts from guide.json."""
import json
import os
import re
import shutil

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/eln')
BOOK = os.path.join(ASSETS, 'patchouli_books/guide')
# Widths of the letters ! to ~ in the small font, and what fits on a page.
WIDTHS = '1344441224424244344444444223434444444444344444444444444444242442444443443343444444434444442124'
LINE, FIRST, NEXT = 114, 14, 16

VOLTS, SIGNALS, FUEL, TRIMMER = 'eln:sixnode:2052', 'eln:sixnode:6401', 'eln:transparentnode:4289', 'eln:sixnode:6080'
# category: (icon, about, [(title, icon, [text or picture])]). A picture is a pair of its name in circuits.json or
# shafts.json and a title. A text that starts with @ and the name of a circuit gets the list of its parts there.
LESSONS = {
    'First Steps': (FUEL, 'Never touched electronics? Start here, and read these in order. The circuits on the pages are running: click what glows, and point at a part to see its name.', [
        ('What Electricity Is', VOLTS, [
            "Think of water in a pipe.\n\n$(l)Voltage$() (volts, V) is the pressure. $(l)Current$() (amperes, A) is how much water flows. $(l)Power$() (watts, W) is one times the other: what the water can do for you.\n\nPressure alone does nothing. Water has to flow, and so does current.",
            ('first', 'A Lamp'),
            "@first",
            "$(l)Build it$()\n1. Place the generator. The cable goes to its front or its back.\n2. Fill it with a bucket of light fuel.\n3. Lay the cable, the switch and the socket in one row.\n4. Click the socket and put the bulb and one cable in its window. Without that cable in it, the lamp does not join the line.",
            "5. Click the generator with an empty hand to start it.\n6. Click the switch.\n\nOn these pages a wire gets redder with more volts, and the dots show which way the current goes.\n\n$(l)Show blocks$() turns the symbols into the blocks you place."]),
        ('Four Voltages', 'eln:sixnode:2060', [
            "There are four cables, and each bears so many volts:\n\nLow, green: 50 V\nMedium, blue: 200 V\nHigh, orange: 800 V\nVery High, red: 3200 V\n\nA machine has its voltage in its name. With less it is slow. With a third more it soon breaks, and so does a cable.",
            "Why not always 50 V? Because power is volts times amperes. 1000 W are 20 A at 50 V, but only 5 A at 200 V.\n\nCurrent is what makes a cable hot. More volts bring the same power with less current, so less is lost on the way.\n\nWhen something breaks, the chat tells you what it was and why."]),
        ('Plus, Minus and Ground', 'eln:sixnode:128', [
            "Current goes around in a circle: out at the plus, through your machine, and back in at the minus.\n\nHere you need no wire for that: the $(l)ground$() is the way back. Generators, lamps and machines are tied to it inside. It is 0 V.",
            ('floating', 'The Wrong Way'),
            "This looks right, and does nothing. The front AND the back of a Fuel Generator are its plus. So there are 52.5 V above the resistor and 52.5 V below. The same pressure on both ends: nothing flows.\n\nThe switch grounds the lower wire. That stalls the generator: now nothing holds the current back.",
            ('grounded', 'The Right Way'),
            "End the lower wire in a $(l)Ground Cable$() instead. Now there are 52.5 V above and 0 V below, and current flows.\n\nRemember: a resistor, coil or capacitor has no ground inside, so one end needs a way to a Ground Cable. A lamp or a macerator does not.",
            "$(l)Why does my solar panel make -11 V?$()\n\nIt has a plus on one side and a minus on the other, and neither is tied to the ground. So both float around zero, and you measured the minus.\n\nPut a Ground Cable on the side that reads below zero. The other side then has the whole voltage."]),
        ('Which Side Is Which', 'eln:shared_item:7692', [
            "Small parts lie flat on the floor, and have sides that matter. If one does not join its cable, it lies the wrong way.\n\nClick it with the $(l)Wrench$() to turn it by a quarter.\n\nMost have two ends, left and right. A relay has its signal at the front. A chip gives its answer at the front.",
            "$(l)Machines$() do not turn. They face you when you place them. Break one and place it again from another side.\n\nShaft machines have the axle left and right, and the cable at the front or the back.\n\nSo stand before the whole row, always look the same way, and place one beside the other."]),
        ('Measuring', 'eln:shared_item:896', [
            "You cannot see electricity, so measure it. Click a cable with the $(l)MultiMeter$(): it tells volts and amperes.\n\nVolts but 0 A: nothing uses it.\n0 V: the source is off, or this wire is grounded.\n\nTo see a curve, use a probe and a logger.",
            ('probe', 'Probe and Logger'),
            "@probe",
            "1. The back of the probe goes to the cable.\n\n2. Click the probe. Put the same kind of cable in its slot, or it does not join.\n\n3. Set the \"voltage for 100% output\" to 100. The probe turns 0 to 100 V into a signal of 0 to 5 V. So 50 V give 2.5 V.",
            "4. Signal Cable leads from the front of the probe to the back of the logger, the side away from its screen.\n\n5. Click the logger, open its settings, choose volts, and give it the same 100. Now it shows real volts.\n\nPaper in its slot lets you print the curve.",
            "The $(l)Electrical Probe$() is another one. It goes INTO the line: the cable passes from its left to its right, and the signal leaves at the front. It can also read amperes and watts."]),
        ('Signals', TRIMMER, [
            "A signal is a message, not power. It runs on $(l)Signal Cable$() and goes from 0 to 5 V.\n\n0 V is no, or nothing.\n5 V is yes, or everything.\n2.5 V is half.\n\nSo 4 V at an engine's throttle mean four fifths of its fuel.",
            "Signal Cable and power cable do not join. A $(l)probe$() turns power into a signal. A $(l)relay$() is a switch that a signal moves.\n\nThe $(l)Signal Trimmer$() gives a signal that you choose: click it. The Signal Source is only for creative mode.",
        ]),
        ('Direct and Alternating', 'eln:sixnode:6017', [
            "$(l)Direct$() current always goes one way. $(l)Alternating$() current turns around again and again. In a real power plant that makes a sine wave.\n\nHere every generator, panel and battery gives direct current, also those on a shaft. The world counts in steps of a twentieth of a second, too slow for a real sine wave.",
            "So behind a generator, a rectifier has nothing to do.\n\nTo play with alternating voltage, make it yourself with four relays: the Inverter in the chapter Converters. Put the Rectifier behind it, and it is direct again.\n\nIt has corners instead of a round wave."]),
    ]),
    'The Parts': ('eln:sixnode:6144', 'What each part does, one at a time. From these you build everything else.', [
        ('Resistor', 'eln:sixnode:6144', [
            "A narrow spot in the pipe. It holds the current back, and turns what it takes into heat.\n\nIts size is in ohms. Volts divided by ohms are the amperes: 50 V at 10 ohms push 5 A.\n\nMore coal dust in its window means more ohms: 36 are 10, 48 are 100.",
            ('divider', 'Half the Voltage'),
            "@divider",
            "Two in a row share the voltage. Two of the same share it in half, so between them you find 26 V. That is a $(l)voltage divider$().\n\nIt is good for a small signal, and bad for power: half of everything becomes heat.\n\nA hot resistor breaks. Take more ohms, or a Thermal Dissipator."]),
        ('Capacitor', 'eln:sixnode:6176', [
            "A small tank beside the pipe. It fills when the pressure rises, and gives back when it falls. So it keeps a voltage even.\n\nIts size is in farads (F). It goes between the line and the ground.",
            ('capacitor', 'Filling Up'),
            "@capacitor",
            "In its window:\n\n$(l)Redstone$() makes it larger.\n$(l)Dielectric$() lets it bear more volts, but makes it smaller.\n\nEmpty it is 0 F and does nothing.\n\nWatch the curve: fast at first, then slower, as the pressure on both sides becomes the same."]),
        ('Coil', 'eln:sixnode:6178', [
            "A heavy water wheel in the pipe. It is slow to start, and slow to stop: a coil keeps the current as it is.\n\nIf you cut it off, it pushes on, and its voltage rises until the current finds a way. A boost converter lives from that.",
            ('coil', 'Slow to Start'),
            "@coil",
            "The $(l)Power Inductor$() needs a Ferromagnetic Core and Copper Cable in its window. Empty it lets nothing through.\n\nIts size is in henry (H). 13 cables make 10 H. More cables make more.\n\nA better core lets the current through more easily."]),
        ('Diode', 'eln:sixnode:6145', [
            "A valve that opens one way only. Current goes with the arrow and stops at the bar.\n\nIt costs about a volt. Mind its limit: 10 A for the small one.",
            ('diode', 'With and Against'),
            "@diode",
            "The way it lies is easy to get wrong. If nothing comes out, turn it twice with the Wrench.\n\n$(l)What it is good for$()\n\nBetween a generator and a battery, it keeps the battery from flowing back when the generator stops.\n\nFour of them make a rectifier."]),
        ('Relay and Oscillator', 'eln:sixnode:6986', [
            "A $(l)relay$() is a switch for signals. Above 3.5 V at its front it closes, below 1.5 V it opens. The power goes from its left to its right.\n\nThe $(l)Oscillator Chip$() switches by itself: it gives 0 V and 5 V in turn. Together they switch power on and off, again and again.",
            "How fast the oscillator beats depends on the signal at its BACK. How long each half takes:\n\n2.5 V: 0.4 seconds\n3 V: 0.25 seconds\n4 V: 0.15 seconds\n5 V: 0.05 seconds\n\nA Signal Trimmer gives it that. Then Signal Cable leads from the front of the chip to the front of the relay."]),
    ]),
    'Shafts and Engines': ('eln:transparentnode:529', 'Turbines, motors and generators on an axle. Click the buttons on the pages before you build it.', [
        ('How a Shaft Works', 'eln:transparentnode:530', [
            "An engine turns an axle, and a generator on the same axle makes power from that. Everything on one axle turns at the same speed, counted in rad/s.\n\n200 rad/s is good. Above $(l)250$() it breaks.\n\nClick a part with an empty hand: it tells its speed.",
            "More drive than load: it gets faster. More load than drive: it gets slower.\n\nThe voltage follows the speed. A 200V Generator gives 200 V at 200 rad/s, and 100 V at 100.\n\nA Flywheel makes all of this slower, so you have more time to react.",
            "$(l)A generator is also a motor.$() If its cable has more volts than it makes itself, it turns the axle. That is how you start a gas turbine.\n\nIt also means that a battery turns the axle when the engine stops, until the battery is empty. A diode in the cable prevents that.",
            "$(l)How strong is it?$()\n\n50V Generator: 0.5 kW\n200V Generator: 2.5 kW\nRadial Motor: 3.4 kW\nGas Turbine: 8.5 kW\nSteam Turbine: 16 kW\n\nOne generator is too small for a whole turbine. Put several on one axle, or give the turbine less.",
            "$(l)Building a line$()\n1. Stand before the row and always look the same way.\n2. Place the parts side by side, so that their axles meet.\n3. Join them while they stand still. If two parts turn at very different speeds, they explode when they touch. A Clutch joins them safely."]),
        ('Starting a Gas Turbine', 'eln:transparentnode:521', [
            "It burns its fuel only above $(l)159 rad/s$(). Below that it just sits there, full tank or not. Something has to turn it first, like the starter of a car.\n\nThe starter is the generator on its own axle. Give that generator power.",
            ('gas', 'The Starter'),
            "$(l)You need$()\n1 x Gas Turbine\n1 x Simple Shaft\n1 x 200V Generator\n1 x 200V Fuel Generator\n1 x Medium Voltage Switch\nMedium Voltage Cable\n\nTurbine, shaft and generator in one row. Cable from the 200V Generator to the switch, and from there to the Fuel Generator.",
            "1. Fill the turbine and the Fuel Generator.\n2. Close the switch and start the Fuel Generator.\n3. Wait about 8 seconds.\n4. Click the turbine with an empty hand. Above 159 rad/s it burns.\n5. Open the switch. The turbine now runs alone, and the 200V Generator gives power.",
            "$(l)It does not catch?$()\n\nToo weak: the 50V pair needs over a minute. Use 200 V.\nToo heavy: a Flywheel makes the start much longer.\nToo much load: join your machines after the start.\n\nWithout a load it stays at about 242 rad/s, just below the limit."]),
        ('Steam Turbine', 'eln:transparentnode:520', [
            "It starts by itself, but only with a lot of steam. At full power it takes $(l)7200 mB$() each second, as much as the largest boiler of Railcraft makes.\n\nWith a small boiler it hardly moves: standing still, it wastes nearly all of its steam. Turning, it wastes little.",
            ('steam', 'Little Steam'),
            "So start it like a gas turbine, with power into its generator. At 150 rad/s a sixth of the steam, 1200 mB each second, is enough for one 200V Generator.\n\nThis page has that much. Try it without the starter, too.\n\nThen switch on a load, or it gets too fast and breaks."]),
        ('Radial Motor', 'eln:transparentnode:522', [
            "It needs no starter: fuel in, and it turns. But it does not know when to stop.\n\nWith nothing to hold it back it passes 250 rad/s after about ten seconds, and breaks.",
            ('runaway', 'Too Fast'),
            "A load holds it. But your machines are not always on, and then it runs away.\n\nWhat you want is less fuel when it is fast. That is the $(l)throttle$(): a signal at its foot. 5 V is full fuel, 0 V is none. Without a cable there it takes all it can.\n\nThe next lesson builds the circuit for it.",
            "$(l)Placing it$()\n\nIts body fills three by three blocks behind the axle, and reaches one block below it. So put it on a post one block high.\n\nThe pipe goes to the red box, at one of its two lower blocks. A bucket works anywhere.\n\nThe signal goes to its foot, from any side."]),
        ('Build a Governor', 'eln:sixnode:7937', [
            "A governor keeps the speed. You do the same on a bicycle: look at the speed, compare it with the one you want, and push more or less.\n\n$(l)Look:$() Tachometer\n$(l)Want:$() Signal Trimmer\n$(l)Compare:$() PID Regulator\n$(l)Push:$() the throttle",
            ('governed', 'Held at 200'),
            "$(l)You need$()\n1 x 200V Generator\n1 x Tachometer\n1 x Simple Shaft\n1 x Flywheel\n1 x Radial Motor\n1 x PID Regulator\n1 x Signal Trimmer\n5 x Signal Cable\n\nThe first five in one row, in this order, with the motor at the right end. The motor's post is as high as the floor under all the others.",
            "$(l)Seen from above$()\n\n$(l)Row 1:$() generator, tachometer, shaft, flywheel, motor\n$(l)Row 2:$() nothing, cable, trimmer, PID, cable\n$(l)Row 3:$() nothing, cable, cable, cable\n\nRow 2 lies in front of row 1. Look along the axle to the motor: it has to be on your right.",
            "Turn the parts with the Wrench:\n\nThe $(l)front$() of the PID goes to the cable at the motor's foot. The trimmer is at its $(l)back$(). The tachometer's signal goes around the trimmer into its $(l)right$() side.\n\nSet the trimmer to $(l)4 V$(). The tachometer gives 5 V at 250 rad/s, so 4 V are 200. Click the PID and set $(l)Kp to 5$().",
            "$(l)What the three numbers do$()\n\n$(l)Kp:$() how hard it reacts. Too little is slow, too much swings.\n$(l)Ki:$() how much it learns from an error that stays. It closes the last gap.\n$(l)Kd:$() how much it brakes ahead.\n\nStart with Kp alone.",
            "$(l)For other engines$()\n\nThe same circuit holds a gas turbine. Its throttle is at the front or the back. A steam turbine reacts very slowly, so it needs a load, too.\n\nOn/Off and Analogic Regulators are something else: they go into a heat furnace, and hold a temperature."]),
    ]),
    'Converters': ('eln:transparentnode:128', 'Build your own. The DC-DC Converter does the same in one block, but this is more fun.', [
        ('Boost Converter', 'eln:sixnode:6178', [
            "Makes more volts out of few.\n\n$(l)Relay closed:$() a current grows in the coil.\n$(l)Relay open:$() the coil pushes it on through the diode, on top of the 50 V.\n\nThe capacitor keeps the output even in between.",
            ('boost', '50 V to 120 V'),
            "@boost",
            "$(l)Build it$()\n1. The upper row: generator, coil, two cables, diode, three cables.\n2. The lower row: plain cables with one Ground Cable at the end. That is the ground for everything.\n3. The relay leads from the first cable behind the coil down to the ground.\n4. Trimmer, oscillator and relay in a row. The trimmer lies at the back of the chip, and the chip's front looks at the relay's front.",
            "5. The capacitor and the resistor lead from the output down to the lower row. The resistor is your load.\n6. Fill the windows as the list says, set the trimmer to 4 V, and start the generator.\n\n$(l)Never run it without a load.$() With nothing to take the power, the voltage climbs until something breaks.",
            "$(l)If it does not boost$()\n\nSame voltage in and out? The relay does not reach the ground, or gets no beat.\n\nThe generator stalls? The coil is too small or the beat too slow. Use 13 cables and 4 V.\n\n0 V? A coil without its cable and core lets nothing through."]),
        ('Buck Converter', 'eln:sixnode:6176', [
            "Makes fewer volts, and wastes little.\n\nThe relay stands in the line, and is closed half of the time. Coil and capacitor even that out to about half the voltage.\n\nWhile the relay is open, the diode lets the coil draw its current from the ground.",
            ('buck', '50 V to 28 V'),
            "@buck",
            "$(l)Why not two resistors?$()\n\nThey would turn half of the power into heat. Here nothing holds the current back: the relay is either open or closed.\n\nThe arrow of the diode points up, from the ground to the line. The wrong way around, it ties the line to the ground."]),
        ('Inverter', 'eln:sixnode:6017', [
            "Makes alternating voltage: it swaps plus and minus at the load, again and again.\n\n$(l)Beat off:$() B and C are closed. The current comes down through B, runs to the left through the load, and leaves through C.\n$(l)Beat on:$() A and D are closed. Now it runs to the right.",
            ('inverter', 'Four Relays'),
            "@inverter",
            "All four relays get the same signal. Set B and C to rest $(l)closed$() in their window, and leave A and D open: so the pairs take turns.\n\nNever close A and C together, or B and D: that leads straight to the ground.\n\nMore volts at the trimmer make a faster beat.",
            "$(l)One phase or three?$()\n\nThis is one phase: two wires that swap. Start with it.\n\nThree phases have three wires, and each wants two relays of its own, one to the plus and one to the ground. That makes six. Each pair needs its own beat, a third of a turn after the one before.\n\nNothing here asks for three phases. It is for the fun of it."]),
        ('Rectifier', 'eln:sixnode:6145', [
            "The way back from alternating to direct.\n\nWhichever side of the source is the plus, two of the four diodes lead it to the upper wire, and the other two lead back from the ground. The capacitor fills the gaps.",
            ('rectifier', 'Four Diodes'),
            "@rectifier",
            "The source here is alternating. In your world that is the Inverter: take its resistor out, and lead its two ends to where the source is on this page.\n\nBehind a normal generator there is nothing to do: that is direct already.\n\nEach diode on the way costs about a volt."]),
    ]),
}
# What the lists of parts call what is not a part of this mod.
WORDS = {'ore:dustCoal': 'Coal Dust', 'minecraft:redstone': 'Redstone', 'Alternating': 'alternating source'}
KINDS = {
    'Power': ('eln:sixnode:2052', 'Making it, storing it, and bringing it where you need it.'),
    'Motion': ('eln:transparentnode:530', 'Axles, turbines and motors.'),
    'Machines': ('eln:transparentnode:2112', 'What the power is for.'),
    'Signals': ('eln:sixnode:5952', 'Measuring and control.'),
    'Light': ('eln:sixnode:4102', 'Lamps, colours and signs.'),
}


def width(text):
    text = re.sub(r"\$\([^)]*\)", "", text)
    return sum(4 if c == ' ' else int(WIDTHS[ord(c) - 33]) + 1 if '!' <= c <= '~' else 9 for c in text)


def lines(paragraph):
    """The lines of one paragraph, as the book will break them."""
    out = ['']
    for word in paragraph.split(' '):
        longer = (out[-1] + ' ' + word).strip()
        if width(longer) > LINE and out[-1]:
            out.append(word)
        else:
            out[-1] = longer
    return out


def height(paragraph):
    return sum(len(lines(row)) for row in paragraph.split('\n'))


def pages(text, first):
    """Splits a text into pages: between paragraphs, and inside a long one between sentences or lines."""
    out, page, left = [], [], FIRST if first else NEXT
    rest = text.split('\n\n')
    while rest:
        paragraph = rest.pop(0)
        if height(paragraph) > (FIRST if first and not out else NEXT):
            parts = re.split(r'(?<=[.!?] )|(?<=\n)', paragraph)
            most = next(n for n in range(len(parts) - 1, 0, -1) if height(''.join(parts[:n]).rstrip()) <= max(left, FIRST))
            paragraph = ''.join(parts[:most]).rstrip()
            rest.insert(0, ''.join(parts[most:]))
        if height(paragraph) > left:
            out.append(page)
            page, left = [], NEXT
        page.append(paragraph)
        left -= height(paragraph) + 1
    return ['$(br2)'.join(page).replace('\n', '$(br)') for page in out + [page]]


def needs(plan):
    """The list of what a circuit is made of."""
    count = {}
    for tile in ''.join(plan['map']):
        if tile in '=-':
            name = plan.get('cable', 'Low Voltage Cable') if tile == '=' else 'Signal Cable'
        elif tile == '.':
            continue
        else:
            name = plan['parts'][tile]['part']
            holds = plan['parts'][tile].get('holds', {})
            name = WORDS.get(name, name) + (' with ' + ' and '.join(('%d ' % n if n > 1 else '') + WORDS.get(k, k) for k, n in holds.items()) if holds else '')
        count[name] = count.get(name, 0) + 1
    rows = ['%d x %s' % (n, name) for name, n in count.items()]
    full = '\n'.join(['$(l)You need$()'] + rows)
    return full if height(full) <= NEXT else '\n'.join(rows)


def write(path, value):
    path = os.path.join(BOOK, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as file:
        json.dump(value, file, indent=2, ensure_ascii=False)
        file.write('\n')


def key(title):
    return re.sub('[^a-z0-9]+', '_', title.lower()).strip('_')


def entry(category, number, title, icon, parts, circuits=None):
    out = []
    for part in parts:
        if isinstance(part, tuple):
            if len(out) % 2 == 0:
                print('Not beside its text:', part[1])
            kind = ('eln:circuit', 'circuit') if part[0] in circuits else ('eln:shaft', 'line')
            out.append({'type': kind[0], kind[1]: part[0], 'title': part[1]})
        else:
            if part.startswith('@'):
                part = needs(circuits[part[1:]])
            out += [{'type': 'text', 'text': text} for text in pages(part, not out)]
    write('en_us/entries/%s/%s.json' % (key(category), key(title)),
          {'name': title, 'icon': icon, 'category': key(category), 'sortnum': number, 'read_by_default': True, 'pages': out})


def main():
    guide = json.load(open(os.path.join(ASSETS, 'guide.json')))
    circuits = json.load(open(os.path.join(ASSETS, 'circuits.json')))
    shafts = json.load(open(os.path.join(ASSETS, 'shafts.json')))
    shown = [part[0] for lesson in LESSONS.values() for page in lesson[2] for part in page[2] if isinstance(part, tuple)]
    assert sorted(shown) == sorted([*circuits, *shafts]), set(shown) ^ {*circuits, *shafts}
    shutil.rmtree(BOOK, ignore_errors=True)
    write('book.json', {
        'name': 'Electrical Age Guide', 'landing_text': 'How electricity works here, with circuits that run on the page.$(br2)Start with $(l)First Steps$().',
        'subtitle': 'Craftville Edition', 'version': 1, 'creative_tab': 'eln', 'show_progress': False,
        'book_texture': 'patchouli:textures/gui/book_gray.png', 'model': 'patchouli:book_gray'})
    for name, field, code in ('circuit', 'circuit', 'CircuitPage'), ('shaft', 'line', 'SpinPage'):
        write('en_us/templates/%s.json' % name, {'components': [
            {'type': 'header', 'x': 58, 'y': 0, 'text': '#title#'}, {'type': 'separator', 'x': 0, 'y': 12},
            {'type': 'custom', 'class': 'mods.eln.integration.book.' + code, 'x': 0, 'y': 18, field: '#%s#' % field}]})
    number = 0
    for name, (icon, about, entries) in LESSONS.items():
        write('en_us/categories/%s.json' % key(name), {'name': name, 'description': about, 'icon': icon, 'sortnum': number})
        for i, (title, picture, parts) in enumerate(entries):
            entry(name, i, title, picture, parts, circuits)
        number += 1
    for kind, (icon, about) in KINDS.items():
        write('en_us/categories/%s.json' % key(kind), {'name': kind, 'description': about, 'icon': icon, 'sortnum': number})
        for i, page in enumerate(page for page in guide if page['kind'] == kind):
            entry(kind, i, page['title'], page['icon'], [page['text']])
        number += 1
    # GUIDE.md keeps its lists of parts, which only the game can tell.
    path = os.path.join(ROOT, 'GUIDE.md')
    old = dict(re.findall(r'^## (.*)\n(?:.|\n)*?^(\*.*\*)$', open(path).read(), re.M))
    out = ['# Guide to Electrical Age: Craftville Edition', '',
           'The same texts are in the game: in the Electrical Age Guide, a book for Patchouli with circuits that run on its pages, and in JEI or HEI on the information page of each part.', '']
    for page in guide:
        out += ['## ' + page['title'], '', page['text'], '', old[page['title']], '']
    with open(path, 'w') as file:
        file.write('\n'.join(out).rstrip() + '\n')


if __name__ == '__main__':
    main()
