

when creating an event, also create a event entry in discord
* add reference to the channel




Alright, a couple things after going through the github. Completely random order:

* Although you have "Guild" in it. Guild as a domain part is missing, if the app is supposed to be "multi-guild enabled" (so much better than tenant).

Point 1 & 3:
Thanks fo the input, domain model diagram and the requirements are not finished yet.
First rough draft. Need to work on the descriptions and content, is not final. 

Point 2:
We are a bit bound to discord for that.

There are two ways, text channel and forum. I would use text channel as this supports threads.
1 Channel for the event - threads for each table. In a forum you can have ônly posts without threads. 

I want to try to build the model flexible enough to support different ways. For the discord integration it think the setup via text channel as we do in the DGB works best.

I want to make things like titles and text changeable. probably via categories 

Point 3:

Good Idea, need to check how much discord lets you structure a comment, see if that is possible in a way.

Point 4:

Yes, would that would help, use th built-in calendar function. 

Point 5:

When I talked with christian about the infra, he pointed me to a good offer by infomaniac.
free k8s controller where you can attache nodes. He has other smaller projects and want to migrate them to k8s. See also his post in the DGB. his rough estimate was around 60 bucks for all infra stuff.

I plan to make it portable, but it depends what resources you have in mind. serverless functions and static sites are the cheapest else, IMO, a simple server that runs docker is the most cost effective. 

> From the last KuL meeting: We are looking at a better solution for our events. Can I connect you with Mario?

Sure, I'm building it mostly for the DGB would also have a quick chat with christian but I don't think that an issue.