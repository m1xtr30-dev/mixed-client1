Mixed Client (Fabric, Minecraft 1.21.11)

Keys: Right Shift = menu, hold C = zoom (change in Controls).
Block ESP list: .minecraft/config/mixed-blocks.txt (restart after editing).

BUILD (needs JDK 21 and Gradle 9.2.1)
  Open a terminal in this folder and run:  gradle build
  The mod is build/libs/mixed-client-1.0.0.jar (not the -sources one).

BUILD WITHOUT INSTALLING ANYTHING
  Upload this whole folder, including the hidden .github folder, to a new
  GitHub repository. Open Actions, wait for "build", download "mixed-client".

INSTALL
  Install Fabric Loader for 1.21.11, then put the jar and Fabric API
  in .minecraft/mods.

