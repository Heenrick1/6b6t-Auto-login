6b6t Auto Login Portal - Meteor addon (adds a "6b6t Login" tab to the Meteor GUI)

mc-26.1.2    -> Minecraft 26.1.x (26.1, 26.1.1, 26.1.2)
mc-26.2      -> Minecraft 26.2.x (26.2, 26.2.1)
mc-26.3      -> Minecraft 26.3.x
mc-1.21.11   -> Minecraft 1.21.11

Build only the one you need: open that folder in a terminal and run: gradlew build
Or run build-all.bat to build all four. Needs JDK 25 (also covers 1.21.11).
Take the jar in build/libs that does NOT end in -sources or -dev.
Needs in mods: Fabric Loader, Meteor Client (same MC version), Meteor's Baritone fork.

Settings are in the "6b6t Login" tab in the Meteor GUI (not a module).
Add accounts as one line per account: username:password
The addon matches the line to whichever account you're currently logged into
and uses that password; accounts not in the list are left alone.
Settings are saved to config/meteor-6b6t-login.properties (plain text).

The tab also has an "Import usernames into Meteor's account list" button.
It reads the usernames from your accounts list and adds a Cracked account
for each one that isn't already in Meteor's own Accounts tab, so you don't
have to add dozens of accounts there by hand. It only imports usernames
(Meteor's account list doesn't store a password for Cracked accounts), and
it skips any username already present (case-insensitive), so it's safe to
click more than once.
