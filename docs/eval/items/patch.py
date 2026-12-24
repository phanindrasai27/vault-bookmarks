# One or two ordinary context sentences appended to the shorter paragraphs so every
# context is a long paragraph rather than a short one. Appended at the end, so no
# answering-sentence position is changed by this step.
EXTRA = {
"A03": "Volunteers have also begun recording the names written on the back of each photograph, which the catalogue does not yet include.",
"A06": "The archive shares a conservation studio with the county record office, two miles away.",
"A08": "The translator has since been commissioned for another title by the same press.",
"A10": "The club meets on Saturday mornings in the school's design technology room.",
"A12": "The main building's hall is also used for assemblies and for the breakfast club.",
"A14": "The warehouse is open to volunteers on weekday mornings and on the first Saturday of the month.",
"A15": "The choir has twenty-eight singers and rehearses on Monday evenings in the church hall.",
"A17": "The estate's keeper walks the path twice a week during the open season.",
"A18": "The co-op's honey is sold at two farmers markets and through a shop in the village.",
"A20": "The timetable was unchanged by the access work, though two stations lost car park spaces to the new lifts.",
"A22": "The shop takes most of its work from local businesses and from two schools in the town.",
"A23": "The winter show runs until the middle of March, when the galleries close for repainting.",
"A24": "The committee has already booked the field for next year, at a slightly higher fee.",
"A25": "The pool is run by the council's leisure trust and employs a manager and six lifeguards in season.",
"A26": "The museum's front desk is staffed by two part-time assistants who have no archival training.",
"A27": "The parish's precept will rise by about three per cent to cover the inspections.",
"A28": "The neighbouring department's machine is booked out for most of the summer.",
"A29": "The centre's committee meets quarterly and publishes its minutes on the noticeboard.",
"A30": "The shop opens at seven on weekdays and at eight on Saturdays, when it shuts at one.",
"A31": "The theatre seats three hundred and forty and stages about eight productions a year.",
"A32": "The workshop sells refurbished bikes from the front of the unit and takes cards only.",
"B01": "The station's crew numbers about twenty, with a core of eight who turn out most often.",
"B02": "The cafe's lease runs for another four years, with a break at two.",
"B03": "The pool is owned by the council and hired by the hour.",
"B04": "The tower is one of six in the benefice, and only this one has a full ring.",
"B05": "The department has run the trip for nine years and has never lost a day to weather before.",
"B06": "The hardware shop has traded on the high street since the 1970s.",
"B07": "The estate's woodland plan is reviewed every ten years by an independent adviser.",
"B08": "The hall is run by a trust and has no full-time staff.",
"B09": "The extension was designed by an architect from the next town and took eleven months to build.",
"B10": "The junior side pays the club a small fee for each season.",
"B11": "The shop's deliveries go out twice a week in the farm's own van.",
"B12": "The league covers clubs from three counties and reorganises its divisions every two years.",
"B13": "The warehouse is leased from a haulage firm and is shared with the museum's workshop.",
"B14": "The recreation ground is also used for cricket in summer and for a bonfire in November.",
"B15": "The building is owned by the nursery and is not leased.",
"B16": "The hall is booked most weekends from September to March.",
"B17": "A counter on the eastern section suggests the path is walked end to end by about two hundred people a year.",
"B18": "The lock-up is unheated and has no running water.",
"B19": "The hall is let at weekends for parties and on weekday mornings to a mother and toddler group.",
"B20": "The cafe asks for a small donation towards parts and keeps a box of spares from broken items.",
"B21": "The reserve has no cafe and no visitor centre, only a car park and an information board.",
"B22": "The brewery owns four pubs in the county and lets them all to tenants.",
"B23": "The minibus is kept in the school's car park and charged from a socket in the caretaker's store.",
"B24": "The association holds its annual general meeting in the church hall each February.",
}

# Four Set B items rewritten to spread the failure types: as first drafted, thirteen
# of the twenty-four were missing quantities.
OVERRIDE = {
"B02": dict(
 q="Why was the breakfast special taken off the menu?",
 why="The paragraph records the change and the customers' reaction to it, and never gives the owner's reason. The card-only till is the only change with a motive attached, and that motive is about queueing, not about the menu.",
 reach="Regulars have complained about the loss of the breakfast special."),
"B09": dict(
 q="When will the extra care assistant start on the late shift?",
 why="A request has been made and nothing has been decided. There is no start date, no rota, and no indication that the request was approved, so the question asks about a state the passage has not reached.",
 reach="Staffing was not increased, and the manager has asked for one more care assistant on the late shift."),
"B14": dict(
 q="Who will pick the fruit once the trees are cropping?",
 why="The parish hopes volunteers will take it on and says no group has come forward. That is an absence of an arrangement rather than an arrangement, so no picker can be named.",
 reach="The parish hopes volunteers will take on picking, but no group has come forward."),
"B16": dict(
 q="Which grant paid for the insulation and the glazing?",
 why="A grant is named only by its kind. The passage gives no funder, no scheme name, and no amount, so the reader learns that a grant existed and nothing about which one.",
 reach="The work was paid for by a grant and by the hall's own reserves, which are now low."),
}

OVERRIDE.update({
"B01": dict(
 why="No count is given for any year. The paragraph reports only that call-outs have fallen since the path was rerouted, which gives a direction of change and nothing to count. The numbers that do appear, twice a month for exercises and about twenty in the crew, are about training and staffing, not rescues."),
"B13": dict(
 q="What temperature and humidity should the store be kept at?",
 why="The conservator calls the conditions adequate but not controlled, and no target figure, standard, or specification is given. The paragraph describes the problem with the current store and never states the conditions a new one would have to meet.",
 reach="Humidity fluctuates with the weather, and there is no fire suppression beyond extinguishers."),
"B15": dict(
 q="What would happen to the nursery if no buyer came forward?",
 why="A condition on selling is stated and no alternative is. The passage says the owner would sell to a buyer who kept it running as a nursery, and says nothing about closure, a timescale, or what happens if no such buyer appears.",
 reach="The nursery's owner has said she would sell if a buyer would keep it running as a nursery."),
})

TYPE = {
"B01": "quantity absent", "B02": "motive not stated", "B03": "quantity absent",
"B04": "quantity absent", "B05": "unnamed instance", "B06": "motive not stated",
"B07": "quantity absent", "B08": "pending state", "B09": "pending state",
"B10": "pending state", "B11": "quantity absent", "B12": "measure absent, direction only",
"B13": "standard or specification absent", "B14": "no arrangement made",
"B15": "contingency not stated", "B16": "source of funding unnamed",
"B17": "presupposition not granted", "B18": "quantity absent",
"B19": "quantity absent", "B20": "quantity absent", "B21": "quantity absent",
"B22": "prior state not stated", "B23": "attribute of a different referent",
"B24": "date absent",
}
