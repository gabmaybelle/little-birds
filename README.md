# Little Birds

Make your cottage cozier with a bird or two.

Minecraft's pets follow you around or sit where you left them. None of them live in the house.
Little Birds adds little pet birds, budgies, cockatiels, lovebirds, canaries and zebra finches,
that make a perch their own: they chatter when you come in, nap at dusk, ride on your shoulder when you ask,
sing in the morning, and are glad when you come home. A companion for the cottage, not a creature to
collect.

**Five birds so far:** the budgie in four colours, the cockatiel in three with a crest that
lifts when it whistles hello, the lovebird in three, which lives in a pair that shares one
perch, the canary in three, a song bird that sings every morning (and for a treat), and the
zebra finch in three, the smallest, which keeps near its fellows, shares a perch with one, and
answers a phrase it hears with one of its own. The song birds keep to their perches rather than a
shoulder. All are tamed with seeds. A tamed bird makes a perch its home, where it sits by day and
sleeps at night, and stays when you go out; it chirps and bobs when you come back after a while
away; it rides your shoulder only when asked (sneak-use it), through jumps, falls and portals;
use a perch to call your bird to it. Feed two tamed birds of a kind and they make a chick; a
millet spray is the treat, and a bird nibbles a snack from your farm. Wild birds live in
savannas, budgies on jungle edges too, canaries in flower forests, meadows and cherry groves, and
zebra finches in plains, with a settings file to turn that off. More birds to come.

Minecraft 1.21.1, Fabric and NeoForge (this branch; `main` is the 26.3 build). Made by Gabby. The birds' voices are cut from public-domain
(CC0) recordings of real birds on Freesound: budgies by much_username, tomattka and squashy555,
a cockatiel by Tairblenn, lovebirds by 5ro4, bowlingballout and xv920, canaries by DaniloSFX,
ReadeOnly and brfindla, zebra finches by TheKingOfGeeks360 and petebuchwald.

Playing Bedrock? [Little Birds for Bedrock](https://github.com/gabmaybelle/little-birds-bedrock) is
the same birds as an add-on.

## Building

```
./gradlew build
```

The jars land in `fabric/build/libs/` and `neoforge/build/libs/`. The in-game tests:

```
./gradlew :fabric:runClientGameTest
./gradlew :neoforge:runGameTestServer
./gradlew :neoforge:runClientTest
```

The Fabric one opens a real game. Both take `-PcompatMods=<folder>` to load the mods in that folder
too (`node tools/fetch-test-mods.js fabric|neoforge <folder>` fetches the ones the mod is tested with).

## Licence

MIT.
