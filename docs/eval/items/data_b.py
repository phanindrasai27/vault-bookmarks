# Set B: questions a reader could plausibly ask about the paragraph that the
# paragraph does not properly answer. `reach` is the sentence a reader would
# grab for, stored verbatim; its position is computed by build.py.
B = []

def b(id, topic, para, q, why, reach, note=""):
    B.append(dict(id=id, topic=topic, para=para, q=q, why=why, reach=reach, note=note))

b("B01", "Lifeboat station",
 "The lifeboat station at Porthcawl has run an inshore boat since 1968 and added an all-weather boat in 1994. The crew is made up of volunteers, most of whom have other jobs in the town, and the launch officer is elected by the crew every three years. Call-outs have fallen since the coast path was rerouted inland, though the boat is still launched for swimmers and for boats that drag their moorings. Training night is a Wednesday, and the boat is exercised at least twice a month. A new boathouse was completed last year with money from a legacy and a grant.",
 "How many call-outs did the station have last year?",
 "No count is given for any year. The paragraph reports only that call-outs have fallen since the path was rerouted, which gives a direction of change and nothing to count. The nearest thing to a number is the training figure, twice a month, which is about exercises, not rescues.",
 "Call-outs have fallen since the coast path was rerouted inland, though the boat is still launched for swimmers and for boats that drag their moorings.")

b("B02", "Cafe refit",
 "The cafe on Bridge Street closed for three weeks in February for a refit. The work replaced the counter, the floor, and the kitchen extractor, and it added a second toilet. The owner used a local builder who had done the flat above two years before. The cafe reopened with a shorter menu and a card-only till, which the owner says has cut queueing at lunchtime. Regulars have complained about the loss of the breakfast special. Takings in the first month after reopening were higher than in the same month last year.",
 "How much did the refit cost?",
 "No figure appears anywhere. The paragraph lists what was replaced and who did the work, and it reports a change in takings, but it never states a price, a budget, or a quote. Cost can be asked about but not answered from the text.",
 "The work replaced the counter, the floor, and the kitchen extractor, and it added a second toilet.")

b("B03", "Swimming club",
 "The swimming club has about a hundred and forty members and trains at the municipal pool on three evenings a week. Coaching is shared between two former competitive swimmers and a parent who took a teaching qualification. The club's fees cover pool hire but not travel to galas, which members pay for themselves. Last season the club entered four galas and came away with eleven medals, its best return in a decade. The committee has discussed hiring the pool for an extra session but has not costed it.",
 "How much would an extra weekly pool session cost the club?",
 "The paragraph says the idea was discussed and never costed, so the figure does not exist in the text and the text says so. The question is answerable in principle by the committee, not from this passage.",
 "The committee has discussed hiring the pool for an extra session but has not costed it.")

b("B04", "Church bell restoration",
 "The tower's six bells were rehung last year after a survey found two of the headstocks cracked. The work was done by a firm from the next county that specialises in change ringing installations. The bells were tuned and the tenor was recast, since it had been cracked since the 1950s and could not be repaired. The ringers now meet on Thursday evenings, and a quarter peal was rung at Christmas. The tower's faculty required that the old frame be kept, so the new fittings sit inside it.",
 "How much did the restoration cost the parish?",
 "The passage describes the scope of the work in some detail and names who did it, but it gives no sum, no appeal total, and no grant. A reader looking for the cost finds only the work.",
 "The tower's six bells were rehung last year after a survey found two of the headstocks cracked.")

b("B05", "School field trip",
 "The geography department took forty pupils to the coast for a three-day field trip in October. The group measured beach profiles at two sites and surveyed the dunes behind the northern beach. Fieldwork was cut short on the second day by rain, and one site was visited only briefly. Pupils wrote up their results in class the following week and produced posters that are now displayed in the corridor. The department hopes to repeat the trip next year, though the coach cost has risen.",
 "Which of the two sites was visited only briefly?",
 "The text says one site was visited briefly without saying which. Two sites are named as places worked, but only one of them is identified, the northern beach, and the brief visit is not tied to either. Resolving it needs a detail the passage withholds.",
 "Fieldwork was cut short on the second day by rain, and one site was visited only briefly.")

b("B06", "Post office counter",
 "The post office on the high street moved into the back of the hardware shop in April after the previous premises were sold. The counter is open five days a week and closes at half past three, earlier than the shop itself. The sub-postmaster is the hardware shop's owner, who took on the role after two others declined it. Banking services are limited to deposits and withdrawals, and the counter cannot handle passport applications. Customers have asked for Saturday opening, but the shop's insurance does not cover cash handling at weekends.",
 "Why did the two other candidates decline the sub-postmaster role?",
 "The passage reports that two others declined and gives no reason. It supplies a reason for something else, the absence of Saturday opening, which is an insurance constraint rather than a candidate's motive.",
 "The sub-postmaster is the hardware shop's owner, who took on the role after two others declined it.")

b("B07", "Larch felling",
 "A stand of larch on the estate was felled in the winter after a survey found Phytophthora in three trees. The timber was sold to a sawmill that uses it for fencing, since larch from an infected stand cannot be certified for construction. The area has been replanted with a mix of oak and birch, which the estate's forester expects to be more resistant. Deer fencing went up around the new planting in March. The estate will thin the stand in about fifteen years.",
 "How much timber did the felled stand yield?",
 "There is no volume, tonnage, or acreage for the felled crop. The paragraph says the timber was sold and what it was used for, which invites the question without supporting an answer.",
 "The timber was sold to a sawmill that uses it for fencing, since larch from an infected stand cannot be certified for construction.")

b("B08", "Concert hall season",
 "The hall's spring season runs to fourteen concerts, mostly chamber music, with two evenings of jazz. Tickets are sold online and at the box office, and the hall holds four hundred. The season's costs are covered by ticket sales, a small grant, and hiring the hall out for recordings. This year two concerts sold out within a week and three sold fewer than a hundred seats. The board has asked the programmer to look again at the jazz evenings, which have never broken even.",
 "Which jazz artists will be booked next season?",
 "The passage is about the season just gone and a request to reconsider the jazz evenings. No future programme is named, and the request is not a decision, so the question asks about a state the text has not reached.",
 "The board has asked the programmer to look again at the jazz evenings, which have never broken even.")

b("B09", "Care home extension",
 "The care home added a second lounge and a hairdressing room in the extension completed in June. The extension was funded by the home's owner, who also owns two other homes in the county. The new lounge opens onto a terrace with a level threshold, which the home's manager says has made a difference for residents who use frames. Staffing was not increased, and the manager has asked for one more care assistant on the late shift. The home's occupancy has been above ninety per cent for two years.",
 "How many residents use the new terrace?",
 "The passage reports a qualitative effect on residents who use frames and gives no count of users. Occupancy is the only proportion offered, and it describes the home, not the terrace.",
 "The new lounge opens onto a terrace with a level threshold, which the home's manager says has made a difference for residents who use frames.")

b("B10", "Football club pitch",
 "The club's pitch was reseeded last summer with a ryegrass mix and has been sand-slitted twice since. Drainage was the reason for the change, since the old surface held water and three matches were postponed the winter before. The club shares the pitch with a junior side, which plays on Saturday mornings. The reserves play on a council pitch two miles away because the first team's fixtures take priority. The club has applied for a grant towards floodlights but has not heard back.",
 "Did the club get the floodlight grant?",
 "The outcome is pending in the text itself. The paragraph says an application was made and no reply has come, which answers a different question, whether the club knows yet.",
 "The club has applied for a grant towards floodlights but has not heard back.")

b("B11", "Farm shop",
 "The farm shop sells its own beef and lamb, vegetables from two neighbouring growers, and bread baked in the village. The shop opened a cafe in the barn last year, which serves the same meat in sandwiches and pies. Trading has been strong on weekends but thin on Tuesdays and Wednesdays. The family has discussed opening a second shop in the next town but is wary of the rent. The farm's herd is a hundred and twenty head, and it finishes its own animals.",
 "What rent would a shop in the next town cost?",
 "The rent is mentioned only as a worry. No figure, no size, and no comparison with the current premises is given, so the passage raises the cost without supplying it.",
 "The family has discussed opening a second shop in the next town but is wary of the rent.")

b("B12", "Cricket club promotion",
 "The cricket club's second eleven was promoted last season after winning eleven of eighteen matches. The side is made up mostly of players under twenty, several of whom also play for the first eleven when it is short. The ground's square has six strips, and the club has asked the league for permission to prepare a seventh. Nets practice moved to Wednesday evenings because the ground is used for football in winter. The club's president has said the promotion will mean longer travel.",
 "How far will the team have to travel next season?",
 "The passage states that travel will be longer and gives no distances, no list of opponents, and no league geography. The direction of the change is stated, the size of it is not.",
 "The club's president has said the promotion will mean longer travel.")
