# Set A: ordinary comprehension items. Answering sentence is stored verbatim and must
# appear in the paragraph; positions are computed by build.py, never typed by hand.
A = []

def a(id, topic, para, q, ans, ans_sentence, note=""):
    A.append(dict(id=id, topic=topic, para=para, q=q, ans=ans,
                  ans_sentence=ans_sentence, note=note))

a("A01", "Island ferry timetable",
 "The Kilbrennan ferry runs between the harbour and the island four times a day in summer and twice a day in winter. The crossing takes forty minutes in calm weather and can take an hour when the tide runs against the boat. Cars are carried on the two larger crossings, but the early morning sailing is for foot passengers only. The harbour ramp is too short to take vehicles at low water, and the early sailing always leaves near low water. Tickets can be bought at the harbour office or on board, though the office shuts at four. Island residents pay half fare and do not need to book. In August the service adds a late sailing on Fridays, which returns at eleven.",
 "Why is the early morning sailing not open to cars?",
 "Because the harbour ramp is too short to take vehicles at low water.",
 "The harbour ramp is too short to take vehicles at low water, and the early sailing always leaves near low water.")

a("A02", "Bakery breads",
 "The bakery on Mill Street bakes four kinds of loaf: a white, a wholemeal, a seeded rye, and a walnut loaf sold only on Fridays. The rye takes two days from starter to bake and is the only bread made with a levain that is kept apart from the others. When the bakery moved to a larger oven in 2022 the rye began to overproof in the warmer room. The bakers shortened the bulk ferment by an hour and moved the rye to the coolest corner of the bakehouse. Sales of the rye have held steady since then. The walnut loaf, which shares the rye starter, has sold less well, and the owner puts the decline down to its price, which rose twice last year.",
 "What did the bakers change after the move to a larger oven?",
 "They shortened the bulk ferment by an hour and moved the rye to the coolest corner.",
 "The bakers shortened the bulk ferment by an hour and moved the rye to the coolest corner of the bakehouse.")

a("A03", "Library photograph digitisation",
 "The town library began digitising its photograph collection in 2019 with a grant from the county. The collection runs to about nine thousand images, most of them glass negatives from the 1920s. Two staff members were trained to run the scanners, and a volunteer group catalogued the images in the evenings. Progress was slower than planned because every negative had to be cleaned by hand before scanning, a step the original estimate had left out. By the end of 2023 about six thousand images were online. The library now expects to finish in 2027, two years later than the grant assumed.",
 "Why did the digitising take longer than planned?",
 "Every negative had to be cleaned by hand first, which the original estimate had left out.",
 "Progress was slower than planned because every negative had to be cleaned by hand before scanning, a step the original estimate had left out.")

a("A04", "Two clubs sharing a velodrome",
 "Two clubs share the velodrome on alternate evenings: the university side on Tuesdays and the town club on Thursdays. The university side has more riders but fewer coaches, so its sessions are longer and less structured. The town club runs fixed drills and finishes on time, which the track staff prefer. In October the surface began to lift at the top of the banking, and the track was closed for repairs. The town club moved its sessions to a car park circuit and kept its numbers up. The university side cancelled its season, and about half its riders joined the town club by December. Repairs finished in March and the track reopened with a shared booking system.",
 "What did the town club do when the track closed?",
 "It moved its sessions to a car park circuit and kept its numbers up.",
 "The town club moved its sessions to a car park circuit and kept its numbers up.")

a("A05", "Vineyard blocks",
 "The estate has two blocks of the same grape, one on clay and one on gravel, picked about a week apart. The clay block ripens later and gives a heavier wine, while the gravel block is picked first and fermented cooler. In 2021 hail hit the gravel block in June and cut its crop by half, though the clay block escaped. The winemaker blended what remained of the gravel into the clay wine and bottled it under a single label. That wine sold faster than either block had sold on its own. From 2022 the estate has bottled the two blocks separately again, and the gravel bottling now sells for more.",
 "How did the winemaker use what was left of the gravel block in 2021?",
 "He blended it into the clay wine and bottled the result under a single label.",
 "The winemaker blended what remained of the gravel into the clay wine and bottled it under a single label.")

a("A06", "Archive reading room",
 "The archive's reading room closes on the first Monday of each month for cleaning, a rule brought in after a damp outbreak in 2019 damaged a shelf of rate books. The archive holds the borough's records from 1830 onwards and is open to the public three days a week. Visitors must leave bags in a locker by the door and may take only a pencil into the room. Photocopying is not allowed, but a member of staff will photograph a document on request for a small fee. The catalogue is available online, though records added since 2015 are listed only in a paper index kept at the desk.",
 "Why does the reading room close on the first Monday of the month?",
 "For cleaning, a rule brought in after a damp outbreak damaged a shelf of rate books in 2019.",
 "The archive's reading room closes on the first Monday of each month for cleaning, a rule brought in after a damp outbreak in 2019 damaged a shelf of rate books.")

a("A07", "Fire station handover",
 "The station runs two watches, day and night, with a handover at eight. For years the handover took place in the appliance bay with both crews present. A review found that the bay handover delayed the night watch's first vehicle check by up to twenty minutes. Since March the day watch has written its notes before eight and the night watch reads them on arrival, so the two crews no longer meet at the changeover. The union accepted the change on condition that the notes are signed by the officer in charge. Response times for the first call after eight have improved by four minutes on average. The station's watch manager says the notes have also made faults easier to track.",
 "What did the review find?",
 "That the bay handover delayed the night watch's first vehicle check by up to twenty minutes.",
 "A review found that the bay handover delayed the night watch's first vehicle check by up to twenty minutes.")

a("A08", "Small press translation",
 "A small press commissioned a translation of a 1938 novel, with a grant covering half the translator's fee. The translator delivered a draft after fourteen months, and the editor asked for a second pass on the dialogue. That second pass took another five months, longer than the whole first draft had been scheduled to take. By the time it was finished the grant period had closed, and the press paid the balance from its own reserves. The novel appeared two years after commissioning, in a print run of eight hundred copies. It sold out within a year and has been reprinted twice since.",
 "Who paid the rest of the translator's fee once the grant period closed?",
 "The press, out of its own reserves.",
 "By the time it was finished the grant period had closed, and the press paid the balance from its own reserves.")

a("A09", "Farmers market pitches",
 "The Saturday market has fifty stalls and a waiting list of about thirty producers. Stallholders who attend every week keep their pitch from season to season, while those who miss three Saturdays in a season go to the back of the list. The cheese stall has held the same corner for eleven years and is the market's highest-grossing pitch. Last year the committee moved the cheese stall to fit in a new bread stand, and the cheese stall's takings fell by a fifth. The bread stand did well but not well enough to make up the difference, and the cheese stall was moved back in October. The committee now writes pitch changes into the season's plan before any new stall is offered a space.",
 "Why was the cheese stall moved back to its old corner?",
 "Because the bread stand's gains did not make up for the cheese stall's lost takings.",
 "The bread stand did well but not well enough to make up the difference, and the cheese stall was moved back in October.")

a("A10", "Robotics club competition",
 "The club's robot failed its first qualifying run when a wheel hub sheared at the start of the course. The team replaced the hub with a machined part overnight and ran again the next morning. That second run completed the course but stopped short of the top platform, losing points on the final task. The judges later confirmed the stop was caused by a slipping belt rather than the hub. With one qualifying run left, the team tightened the belt and fitted a tensioner. The third run cleared the platform and put the club into the eliminations, where it lost in the first round to the host school.",
 "What caused the robot to stop short of the platform on its second run?",
 "A slipping belt.",
 "The judges later confirmed the stop was caused by a slipping belt rather than the hub.")

a("A11", "Bus route consultation",
 "The 14A runs hourly from the station to the hospital, with a longer gap in the middle of the day. The operator proposed cutting the route to two-hourly to save a vehicle and consulted on the change in the spring. The consultation drew six hundred responses, of which five hundred and eighty opposed the cut. The parish council also objected, and the hospital's estates team wrote in support of the objectors. The operator kept the hourly service but moved the first bus forty minutes later. Hospital staff on early shifts, who had relied on the old first bus, organised a lift rota among themselves. Ridership on the first two morning buses fell by a quarter within three months. The operator has said it will review the timetable again next year.",
 "What did the operator change after the consultation?",
 "It kept the hourly service but moved the first bus forty minutes later.",
 "The operator kept the hourly service but moved the first bus forty minutes later.")

a("A12", "Primary school annex",
 "The primary school has grown by a class a year for six years and has run out of rooms in the main building. Two temporary classrooms were placed in the annex car park in 2020, and a third was added last summer. The annex rooms are reached by a covered walkway and share a single toilet block. The council's estates team says the annex could take a fourth unit if the walkway were widened. Parents have complained about the walkway in winter, because it floods where it meets the annex door. The school's priority for next year's budget is drainage on that path rather than a fourth classroom.",
 "What does the school want to spend next year's budget on?",
 "Drainage on the walkway to the annex.",
 "The school's priority for next year's budget is drainage on that path rather than a fourth classroom.")
