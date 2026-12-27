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
# category: (icon, about, [(title, icon, [text or circuit])]). A circuit is a pair of its name in circuits.json and a title.
LESSONS = {
    'First Steps': (FUEL, 'Read these in order. The circuits on the pages are running: click what glows, and point at a part to see what is in it.', [
        ('Volts and Amperes', VOLTS, [
            "Voltage (V) is how hard the electricity pushes. Current (A) is how much of it flows. Power (W) is one times the other.\n\nNothing flows unless there is a way from the plus to the minus. The minus of most machines is the ground, inside them, so one cable is enough.",
            ('first', 'A Lamp'),
            "Fill the 50V Fuel Generator with a bucket of light fuel and click it to start it.\n\nThe lamp socket needs a 50 V bulb and a Low Voltage Cable in its window.\n\nOn these pages a wire turns red with its voltage, and the dots go the way the current goes."]),
        ('Plus, Minus and Ground', 'eln:sixnode:128', [
            "A voltage is always between two places. The game counts from the ground, which is 0 V.\n\nThe front AND the back of a Fuel Generator are its plus. Its minus is the ground, inside. Lead your circuit from one side to the other, and both ends have the same voltage: nothing flows.",
            ('floating', 'The Wrong Way'),
            "Above and below the resistor are 52.5 V, so nothing goes through it.\n\nClick the switch to ground the lower wire. Now the generator feeds the ground directly, and stalls after a second.\n\nThe right way is to take the lower wire off the generator, and to end it in a Ground Cable.",
            ('grounded', 'The Right Way'),
            "Why does my solar panel make -11 V?\n\nIt has a plus on one side and a minus on the other, and neither is tied to the ground. So the two float around zero, and you measured the minus.\n\nPut a Ground Cable on the side that reads below zero. The other side then has the whole voltage."]),
        ('Measuring', 'eln:shared_item:896', [
            "Click a cable with the MultiMeter to read volts and amperes at that moment.\n\nTo see a curve you need three things: a Voltage Probe, Signal Cable, and a Data Logger.",
            ('probe', 'Probe and Logger'),
            "1. The back of the probe goes to the cable.\n\n2. Click the probe. Put the same kind of cable in its slot, or it will not join.\n\n3. Set the \"voltage for 100% output\". With 100, a line of 50 V gives a signal of 2.5 V, half of 5.",
            "4. Signal Cable leads from the front of the probe to the back of the logger, the side away from its screen.\n\n5. Click the logger, open its settings, choose volts, and give it the same highest value, 100. Now it shows real volts.\n\nPaper in its slot lets you print the curve.",
            "The Electrical Probe is another one. It goes INTO the line: the cable passes from its left to its right, and the signal leaves at the front. It can also read amperes and watts."]),
        ('Signals', TRIMMER, [
            "Signal Cable carries 0 to 5 V. It is a message, not power: 0 is no, 5 is yes, 2.5 is half.\n\nSignal and power cables do not join. A probe turns power into a signal. A relay lets a signal switch power.\n\nIn survival, a signal of your choice comes from the Signal Trimmer: click it to set it. The Signal Source is only for creative mode."]),
    ]),
    'The Parts': ('eln:sixnode:6144', 'What each part does, one at a time.', [
        ('Resistor', 'eln:sixnode:6144', [
            "It holds the current back. More coal dust in its window means less resistance.\n\nTwo in a row share the voltage. Two of the same share it in half. The current turns into heat, so a strong current wants a large resistance, or cooling.",
            ('divider', 'Half the Voltage')]),
        ('Capacitor', 'eln:sixnode:6176', [
            "It fills with charge and gives it back, so it smooths a voltage. Place it between the line and the ground.\n\nEmpty it is 0 F and does nothing. It needs redstone, which makes it larger, and Dielectric, which lets it bear more volts but makes it smaller.",
            ('capacitor', 'Filling Up')]),
        ('Coil', 'eln:sixnode:6178', [
            "The Power Inductor keeps a current going: slow to start, slow to stop. Cut it off, and its voltage rises until the current finds a way.\n\nEmpty it lets nothing through. It needs a Ferromagnetic Core and Copper Cable. With an Optimal Core, 13 cables make 10 H.",
            ('coil', 'Slow to Start')]),
        ('Diode', 'eln:sixnode:6145', [
            "Lets current through one way only. The plus goes to the back of the arrow, and the current leaves at the bar.\n\nIt costs about a volt. Mind its limit: 10 A for the small one.",
            ('diode', 'With and Against')]),
        ('Relay and Oscillator', 'eln:sixnode:6986', [
            "A relay is a switch that a signal moves. It closes above 3.5 V and opens below 1.5 V. The signal goes to its front, the power from left to right.\n\nThe Oscillator Chip gives 0 V and 5 V in turn. How fast depends on the voltage at its BACK, and a Signal Trimmer gives it that.",
            "The voltage at the back, and how long each half of the beat takes:\n\n2.5 V: 0.4 seconds\n3 V: 0.25 seconds\n4 V: 0.15 seconds\n5 V: 0.05 seconds\n\nTo switch a relay, lead the front of the chip to the front of the relay with Signal Cable."]),
    ]),
    'Converters': ('eln:transparentnode:128', 'Build your own. The DC-DC Converter does the same in one block.', [
        ('Boost Converter', 'eln:sixnode:6178', [
            "Makes more volts out of few.\n\nThe relay closes, and current builds up in the coil. The relay opens, and the coil pushes it on through the diode, on top of the 50 V. The capacitor keeps the output even.",
            ('boost', '50 V to 120 V'),
            "The relay goes from behind the coil to the GROUND, not back to the generator.\n\nUse Medium Voltage Cable and a Medium Voltage Relay. The green cable blows up at these voltages.\n\nNever run it without a load. With nothing to take the power, the voltage climbs until something bursts.",
            "If it does not boost:\n\nSame voltage in and out? The lower wire goes back to the generator. Ground it instead.\n\nThe generator stalls? The coil is too small or the beat too slow. Use 13 cables and 4 V at the oscillator.\n\n0 V? A coil or a probe without its cable lets nothing through."]),
        ('Buck Converter', 'eln:sixnode:6176', [
            "Makes fewer volts, and wastes little.\n\nThe relay stands in the line and is closed half of the time. The coil and the capacitor even that out to half the voltage. While the relay is open, the diode lets the coil draw its current from the ground.",
            ('buck', '50 V to 28 V')]),
        ('Inverter', 'eln:sixnode:6017', [
            "Makes alternating voltage: the current through the resistor turns around with every beat.\n\nFour relays stand around it. Set two of them, across from each other, to rest closed in their window. The signal decides which pair is closed.",
            ('inverter', 'Four Relays')]),
        ('Rectifier', 'eln:sixnode:6145', [
            "The way back. Whichever side of the source is the plus, two of the four diodes lead it to the upper wire, and the other two lead back from the ground.\n\nThe capacitor fills the short gaps.",
            ('rectifier', 'Four Diodes')]),
    ]),
}
KINDS = {
    'Power': ('eln:sixnode:2052', 'Making it, storing it, and bringing it where you need it.'),
    'Motion': ('eln:transparentnode:530', 'Axles, turbines and motors.'),
    'Machines': ('eln:transparentnode:2112', 'What the power is for.'),
    'Signals': ('eln:sixnode:5952', 'Measuring and control.'),
    'Light': ('eln:sixnode:4102', 'Lamps, colours and signs.'),
}


def width(text):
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
    """Splits a text into pages: between paragraphs, and inside a long one between sentences."""
    out, page, left = [], [], FIRST if first else NEXT
    rest = text.split('\n\n')
    while rest:
        paragraph = rest.pop(0)
        if height(paragraph) > (FIRST if first and not out else NEXT):
            sentences = re.split(r'(?<=[.!?]) ', paragraph)
            most = next(n for n in range(len(sentences) - 1, 0, -1) if height(' '.join(sentences[:n])) <= max(left, FIRST))
            paragraph = ' '.join(sentences[:most])
            rest.insert(0, ' '.join(sentences[most:]))
        if height(paragraph) > left:
            out.append(page)
            page, left = [], NEXT
        page.append(paragraph)
        left -= height(paragraph) + 1
    return ['$(br2)'.join(page).replace('\n', '$(br)') for page in out + [page]]


def write(path, value):
    path = os.path.join(BOOK, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as file:
        json.dump(value, file, indent=2, ensure_ascii=False)
        file.write('\n')


def key(title):
    return re.sub('[^a-z0-9]+', '_', title.lower()).strip('_')


def entry(category, number, title, icon, parts):
    out = []
    for part in parts:
        if isinstance(part, tuple):
            if len(out) % 2 == 0:
                print('Not beside its text:', part[1])
            out.append({'type': 'eln:circuit', 'circuit': part[0], 'title': part[1]})
        else:
            out += [{'type': 'text', 'text': text} for text in pages(part, not out)]
    write('en_us/entries/%s/%s.json' % (key(category), key(title)),
          {'name': title, 'icon': icon, 'category': key(category), 'sortnum': number, 'read_by_default': True, 'pages': out})


def main():
    guide = json.load(open(os.path.join(ASSETS, 'guide.json')))
    circuits = json.load(open(os.path.join(ASSETS, 'circuits.json')))
    shown = [part[0] for lesson in LESSONS.values() for page in lesson[2] for part in page[2] if isinstance(part, tuple)]
    assert sorted(shown) == sorted(circuits), set(shown) ^ set(circuits)
    shutil.rmtree(BOOK, ignore_errors=True)
    write('book.json', {
        'name': 'Electrical Age Guide', 'landing_text': 'How electricity works here, with circuits that run on the page.$(br2)Start with $(l)First Steps$().',
        'subtitle': 'Craftville Edition', 'version': 1, 'creative_tab': 'eln', 'show_progress': False,
        'book_texture': 'patchouli:textures/gui/book_gray.png', 'model': 'patchouli:book_gray'})
    write('en_us/templates/circuit.json', {'components': [
        {'type': 'header', 'x': 58, 'y': 0, 'text': '#title#'}, {'type': 'separator', 'x': 0, 'y': 12},
        {'type': 'custom', 'class': 'mods.eln.integration.book.CircuitPage', 'x': 0, 'y': 18, 'circuit': '#circuit#'}]})
    number = 0
    for name, (icon, about, entries) in LESSONS.items():
        write('en_us/categories/%s.json' % key(name), {'name': name, 'description': about, 'icon': icon, 'sortnum': number})
        for i, (title, picture, parts) in enumerate(entries):
            entry(name, i, title, picture, parts)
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
