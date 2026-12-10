# Maci Laci

A Maci Laci egy Java Swing alapú asztali játék, amely az ELTE Programozási technológia tárgyának keretében készült 2026-ban. A játék célja a piknikkosarak összegyűjtése a vadőrök és az akadályok elkerülésével. Az összes kosár összegyűjtése után új pálya generálódik. A játékos három élettel indul; a játék végén az eredmény adatbázisba menthető.

**Technológiák:** Java, Swing, MySQL, JDBC.

## Irányítás

- Mozgás: W, A, S, D.
- Új játék: az „Új játék” menüpontból.
- Eredménylista: a „Top 10 eredmény” menüpontból (MySQL-kapcsolat szükséges).

## Fordítás és futtatás

JDK 21 vagy újabb szükséges. A ranglista használatához MySQL és MySQL Connector/J is kell.

Linuxon vagy macOS-en, a projekt gyökérmappájában:

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes src/macilaci/*.java
java -cp 'build/classes:lib/*' macilaci.Main
```

A játék adatbázis nélkül is elindítható. Az eredmények mentéséhez és a ranglista megtekintéséhez adatbázis-kapcsolat szükséges.

## Adatbázis beállítása

1. Futtassuk a `macilaci.sql` fájlt MySQL-ben adminisztrátori jogosultsággal.
2. Hozzunk létre egy helyi MySQL-felhasználót saját jelszóval, SELECT és INSERT jogosultsággal a `macilaci.highscores` táblához.
   Példa a felhasználó létrehozására (a helykitöltő jelszót saját jelszóra kell cserélni):

   ```sql
   CREATE USER 'macilaci_user'@'localhost' IDENTIFIED BY 'SAJAT_JELSZO';
   GRANT SELECT, INSERT ON macilaci.highscores TO 'macilaci_user'@'localhost';
   ```

3. Helyezzük a MySQL Connector/J JAR-fájlját a `lib/` mappába. Az eredeti projekt a `mysql:mysql-connector-java:8.0.19` verziót használta. A NetBeans beállításaiban a `mysql-connector-java-8.0.19.jar` név szerepel; eltérő verziónál módosítsuk a könyvtárhivatkozást.
4. A játék indítása előtt állítsuk be az alábbi környezeti változókat Bash terminálban:

```bash
export MACILACI_DB_URL='jdbc:mysql://localhost:3306/macilaci'
export MACILACI_DB_USER='macilaci_user'
read -rs -p 'Adatbázis jelszava: ' MACILACI_DB_PASSWORD; echo
export MACILACI_DB_PASSWORD
java -cp 'build/classes:lib/*' macilaci.Main
```


A projekt NetBeansben is megnyitható; szükség esetén állítsuk be a Connector/J könyvtárat és az adatbázis környezeti változóit.

## A megoldás terve

A program Swing grafikus felület használatával készült. A játéklogikát a GameModel, az alkalmazás ablakát a GameWindow, a játéktábla megjelenítését és az irányítást a GamePanel osztály kezeli.

A játék egy 10×12-es táblán zajlik, amelyet a Board osztály kétdimenziós tömbben tárol. A pályán 12 fa, 8 hegy, 5 kosár és 3 vadőr található. A pályákat véletlenszerűen generálom, a kosarak elérhetőségét szélességi kereséssel ellenőrzöm.

A játékos és a vadőrök osztályait a GameCharacter absztrakt ősosztályból származtatom. A játékos a WASD billentyűkkel mozoghat, a vadőrök mozgását időzítő vezérli.

A grafikus megjelenítéshez elemi grafikai alakzatokat használok. A játékosok eredményeit MySQL-adatbázisban tárolom.

## Osztálydiagram

[![UML-osztálydiagram](docs/uml.png)](docs/uml.png)

Az osztálydiagram a képre kattintva teljes méretben is megtekinthető.

## Implementáció

### Osztályok leírása

#### Main

A program belépési pontja.

* **main():** létrehozza a GameWindow objektumot a Swing eseménykezelő szálán, ezzel elindítja az alkalmazást.

#### GameModel

A játéklogikáért felelős osztály. A board az aktuális pályát, a player a játékost, a rangers lista pedig a vadőröket tárolja. A score az összegyűjtött kosarak száma, a remainingBaskets az aktuális pályán maradt kosarak száma. Az osztály az időszámításhoz szükséges adatokat is tárolja.

* **GameModel():** létrehozza az első pályát és a játékost, elindítja az időszámítást.  
* **getBoard():** visszaadja az aktuális játéktáblát.  
* **getPlayer():** visszaadja a játékost.  
* **getLives():** visszaadja a játékos megmaradt életeinek számát.  
* **getRangers():** visszaadja a vadőrök listájának nem módosítható másolatát.  
* **getScore():** visszaadja az összegyűjtött kosarak számát.  
* **getElapsedTime():** visszaadja az eltelt játékidőt másodpercben.  
* **isGameOver():** ellenőrzi, hogy elfogytak-e a játékos életei.  
* **movePlayer():** kezeli a játékos mozgását, az észlelés ellenőrzését, a kosarak összegyűjtését és a pályaváltást.  
* **moveRangers():** mozgatja a vadőröket, majd ellenőrzi, hogy észlelték-e a játékost.  
* **pause():** rögzíti a szünet kezdetét.  
* **resume():** folytatja a játékot, és figyelembe veszi a szünet időtartamát az időszámításnál.  
* **checkRangerDetection():** ellenőrzi a játékos észlelését, szükség esetén csökkenti az életek számát.  
* **generateLevel():** új pályát generál, sikertelen próbálkozások esetén tartalékpályát használ.  
* **setLevel():** beállítja az új játéktáblát, a vadőröket és a hátralévő kosarak számát.

#### Board

A játéktáblát reprezentáló osztály. A rows és cols a tábla méreteit, a cells kétdimenziós Tile tömb a mezők típusait tárolja.

* **Board():** létrehozza a megadott méretű üres táblát.  
* **getRows(), getCols():** visszaadják a tábla méreteit.  
* **getStartRow(), getStartCol():** visszaadják a pálya bejáratának koordinátáit.  
* **getCell():** visszaadja a megadott mező típusát.  
* **setCell():** módosítja a megadott mező típusát.  
* **isWalkable():** ellenőrzi, hogy a mező a pályán belül található-e, és nincs-e rajta akadály.

#### Tile

Felsorolási típus, amely a játéktábla mezőinek lehetséges típusait tartalmazza: EMPTY (üres mező), TREE (fa), MOUNTAIN (hegy), BASKET (kosár).

#### LevelGenerator

A pályák generálását és ellenőrzését végző osztály. Konstansokban tárolja a pálya méreteit, az objektumok számát, a járőrútvonalak minimális hosszát és a vadőrök generálásához megengedett próbálkozások számát.

* **generateBoard():** létrehozza a pályát, ellenőrzi a mezők elérhetőségét, majd elhelyezi a kosarakat.  
* **generateRangers():** létrehozza a vadőröket a járőrözési feltételek figyelembevételével.  
* **areBasketsReachable():** ellenőrzi a kosarak elérhetőségét a járőrútvonalak figyelembevételével.  
* **createFallbackBoard():** létrehoz egy előre meghatározott tartalékpályát.  
* **createFallbackRangers():** létrehozza a tartalékpályához tartozó vadőröket.  
* **placeItems():** véletlenszerűen elhelyezi a megadott típusú és számú objektumot a szabad mezőkön.  
* **isBoardReachable():** ellenőrzi, hogy minden járható mező elérhető-e a bejárattól.  
* **findReachableCells():** szélességi kereséssel meghatározza a bejárattól elérhető mezőket.  
* **createRandomRanger():** véletlenszerű pozíciójú és irányú vadőrt hoz létre, ha az megfelel a generálási feltételeknek.  
* **markPatrolPath():** megjelöli a vadőr teljes járőrútvonalát, és visszaadja annak hosszát.  
* **pathsOverlap():** ellenőrzi két járőrútvonal átfedését.

#### GameCharacter

A játékos és a vadőrök közös absztrakt ősosztálya. A row és col változók a karakter pozícióját tárolják.

* **GameCharacter():** beállítja a karakter kezdeti pozícióját.  
* **getRow(), getCol():** visszaadják a karakter koordinátáit.  
* **setPosition():** módosítja a karakter pozícióját.

#### Player

A játékost reprezentáló, GameCharacter-ből származó osztály. A lives a játékos megmaradt életeinek számát, a lastMoveTime az utolsó sikeres lépés időpontját tárolja.

* **Player():** létrehozza a játékost a megadott pozícióban.  
* **getLives():** visszaadja a megmaradt életek számát.  
* **move():** ellenőrzi, hogy a játékos léphet-e a megadott irányba, majd sikeres lépés esetén módosítja a pozícióját.  
* **loseLife():** eggyel csökkenti az életek számát, ha még van megmaradt élet.  
* **returnToEntrance():** visszahelyezi a játékost a pálya bejáratához.

#### Ranger

A GameCharacter osztályból származó, vadőrt reprezentáló osztály. A rowChange és colChange változók a mozgás irányát tárolják.

* **Ranger():** beállítja a vadőr kezdeti pozícióját és mozgási irányát.  
* **getRowChange(), getColChange():** visszaadják a mozgási irányhoz tartozó koordinátaváltozásokat.  
* **move():** mozgatja a vadőrt az aktuális irányba, akadály vagy pályahatár esetén megfordítja az irányát.  
* **detectsPlayer():** ellenőrzi, hogy a játékos a vadőrrel azonos mezőn vagy a közvetlenül előtte lévő mezőn található-e.

#### GameWindow

A játék ablakát kezelő, JFrame-ből származó osztály. A panel a játékteret megjelenítő objektum, a livesLabel, scoreLabel és timeLabel az aktuális játékállást megjelenítő feliratok.

* **GameWindow():** beállítja az ablakot, létrehozza az információs sávot és a menüt, majd elindítja a játékot.  
* **createInfoPanel():** létrehozza az életek számát, a pontszámot és a játékidőt megjelenítő panelt.  
* **createMenuBar():** létrehozza a menüpontokat és hozzárendeli az eseménykezelőket.  
* **startNewGame():** új játékmodellt és játékpanelt hoz létre.  
* **updateInfo():** frissíti az információs sáv tartalmát.  
* **showHighScores():** lekérdezi az adatbázisból a tíz legjobb eredményt, és táblázatban jeleníti meg őket.

#### GamePanel

A JPanel osztályból származó osztály, amely a játéktér megjelenítéséért és a billentyűzetes irányításért felelős. A model a játéklogikát kezelő objektumra hivatkozik, a rangerTimer a vadőrök mozgását vezérlő időzítő.

* **GamePanel():** beállítja a panel méretét, létrehozza a billentyűzet eseménykezelőjét és elindítja az időzítőt.  
* **startTimer():** folytatja a játékot és újraindítja az időzítőt, ha még nem ért véget a játék.  
* **stopTimer():** megállítja az időzítőt és szünetelteti a játékot.  
* **paintComponent():** kirajzolja a játéktáblát, az objektumokat, a karaktereket és a vadőrök veszélymezőit.  
* **checkGameOver():** ellenőrzi a játék végét, megállítja az időzítőt és bekéri a játékos nevét.  
* **saveScore():** elmenti a játékos eredményét az adatbázisba, és kezeli az esetleges adatbázishibákat.  
* **drawPlayer(), drawRanger():** kirajzolják a játékost és a vadőröket.  
* **drawDangerCell():** megjelöli a vadőr előtti járható mezőt és a mozgás irányát.  
* **drawTree(), drawMountain(), drawBasket():** elemi grafikai alakzatokkal kirajzolják a pályán található objektumokat.

#### Database

Az adatbázis-kezelésért felelős osztály. A connection a MySQL-adatbázissal létrehozott kapcsolatot tárolja.

* **Database():** létrehozza az adatbázis-kapcsolatot JDBC segítségével.  
* **insertScore():** elmenti a játékos nevét, pontszámát és játékidejét.  
* **getHighScores():** lekérdezi és egy `ArrayList<HighScore>` listában visszaadja a tíz legjobb eredményt.  
* **close():** lezárja az adatbázis-kapcsolatot.

#### HighScore

Egy elmentett eredményt reprezentáló osztály. A name a játékos nevét, a score a pontszámát, az elapsedTime pedig a játékidejét tárolja.

* **HighScore():** inicializálja az eredmény adatait.  
* **getName():** visszaadja a játékos nevét.  
* **getScore():** visszaadja a pontszámot.  
* **getElapsedTime():** visszaadja a játékidőt másodpercben.

#### Test

A játéklogika és a pályagenerálás tesztelésére szolgáló osztály. A successful a sikeres, a total az összes lefuttatott teszt számát tárolja.

* **main():** lefuttatja a teszteket, majd kiírja az összesített eredményt.

Segédmetódusok:

* **check():** kiírja a teszt eredményét és módosítja a számlálókat.  
* **createTestModel():** előkészíti a tesztpályát.  
* **checkLevel():** ellenőrzi a pályagenerálási feltételeket.  
* **checkPatrols():** ellenőrzi a járőrútvonalakat.

A *test* kezdetű metódusok az egyes teszteseteket valósítják meg, amelyek leírása a Tesztelési terv szakaszban található.

### Pályagenerálás

#### A pálya létrehozása

A pálya 10×12 mezőből áll, egy mező mérete 50×50 pixel. A bejárat a (9, 0\) koordinátán található.

A generateBoard() működése:

1. Üres játéktábla létrehozása.  
2. 12 fa és 8 hegy véletlenszerű elhelyezése.  
3. A járható mezők elérhetőségének ellenőrzése az isBoardReachable() metódussal.  
4. Sikeres ellenőrzés esetén 5 kosár elhelyezése, egyébként a pálya elvetése.

A placeItems() a bejárat kivételével összegyűjti a szabad mezőket, majd véletlenszerűen választ közülük. A kiválasztott mezőt eltávolítja a listából.

#### Vadőrök és járőrútvonalak generálása

A generateRangers() három vadőrt hoz létre véletlenszerű pozícióval és mozgási iránnyal.

A generálás feltételei:

* A kezdőpozíció üres mező.  
* A vadőr tud lépni a kezdeti irányába.  
* A járőrútvonal legalább 4 mező hosszú.  
* A járőrútvonal nem érinti a bejáratot.  
* A járőrútvonalak nem fedik egymást.

A markPatrolPath() a vadőr pozíciójából mindkét irányban bejárja és megjelöli a járható mezőket, majd visszaadja az útvonal hosszát.

A korábbi útvonalakat az occupied tömbben tárolom. A pathsOverlap() ellenőrzi, hogy az új útvonal átfedi-e valamelyik korábbit.

Ha 200 próbálkozás alatt nem sikerül három megfelelő vadőrt létrehozni, a pályát elvetem.

#### Elérhetőség vizsgálata

Az elérhetőséget a findReachableCells() metódusban szélességi kereséssel (BFS) vizsgálom. A feldolgozandó koordinátákat sorban, a meglátogatott mezőket a visited tömbben tárolom.

Az algoritmus lépései:

1. A bejárat megjelölése és sorba helyezése.  
2. A sor első elemének kivétele.  
3. A négy szomszédos mező vizsgálata.  
4. Ha a szomszéd járható, még nem volt meglátogatva, és az aktuális mezővel együtt nem alkot két veszélyes mezőt, megjelölése és sorba helyezése.  
5. A 2–4. lépések ismétlése a sor kiürüléséig.  
6. A visited tömb visszaadása.

Az isBoardReachable() a vadőrök elhelyezése előtt ellenőrzi az összes járható mező elérhetőségét.

Az areBasketsReachable() a danger tömbben megjelöli a vadőrök teljes járőrútvonalait, majd ellenőrzi a kosarak elérhetőségét. Egy veszélyes mezőn megengedett az áthaladás, két egymást követő veszélyes mező között azonban nem.

A keresés a teljes járőrútvonalakat vizsgálja, nem a vadőrök pillanatnyi pozícióját.

A kosarak járőrútvonalon is elhelyezkedhetnek.

#### Tartalékpálya

A generateLevel() legfeljebb 100 alkalommal próbál megfelelő pályát generálni. A pályát akkor fogadom el, ha a játéktábla és a vadőrök generálása sikeres, és minden kosár elérhető. Ellenkező esetben a próbálkozások kimerítése után a createFallbackBoard() és a createFallbackRangers() metódusokkal hozom létre a tartalékpályát.

A tartalékpályán a vadőrök három vízszintes útvonalon járőröznek, a kosarak a pálya alsó részén, az útvonalakon kívül találhatók.

### Játéklogika

#### A játékos mozgása

A GameModel movePlayer() metódusa a billentyűhöz tartozó sor- és oszlopváltozást kapja meg. A Player move() ellenőrzi a mozgási időkorlátot és az isWalkable() segítségével a célmezőt.

#### A vadőrök mozgása és a játékos észlelése

A vadőr mozgási irányát a rowChange és colChange változók határozzák meg. Akadály vagy pályahatár esetén a vadőr megfordul, a pozíciója nem változik.

A detectsPlayer() true értéket ad vissza, ha a játékos:

* a vadőrrel azonos mezőn található;  
* a vadőr előtti mezőn található.

Egy egység távolság 50 pixelnek felel meg. A vadőr előtti járható mezőt piros háttérrel és nyíllal jelölöm.

A játékos sikeres lépése és a vadőrök mozgatása után a checkRangerDetection() ellenőrzi az észlelést. Észlelés esetén a játékos elveszít egy életet, és ha még van élete, visszakerül a bejárathoz. Életvesztéskor a pálya állapota és a pontszám nem változik.

#### Kosarak összegyűjtése és pályaváltás

Ha a játékos sikeres lépése után nem történt észlelés, megvizsgálom a mező típusát. Kosár esetén:

1. a mező típusa EMPTY-re változik;  
2. a score értéke eggyel nő;  
3. a remainingBaskets értéke eggyel csökken.

Ha a remainingBaskets értéke nulla, új pálya generálódik, és a játékos az új pálya bejáratához kerül. A pontszám, az életek és a játékidő megmaradnak.

#### A játék vége

Ha az életek száma nullára csökken, a karakterek mozgása és az időszámítás leáll. A checkGameOver() megjeleníti a pontszámot, és bekéri a játékos nevét.

### Időzítés és szüneteltetés

A vadőrök mozgását Swing Timer vezérli 600 ms-os időközönként. A játékos két sikeres lépése között legalább 200 ms-nak kell eltelnie, amit a lastMoveTime változó segítségével ellenőrzök.

Az időszámításhoz használt változók:

* **startTime:** a játék kezdetének időpontja.  
* **endTime:** a játék végének időpontja.  
* **pauseStartTime:** a szünet kezdetének időpontja.  
* **totalPausedTime:** a befejezett szünetek összesített időtartama.

A getElapsedTime() számítása:

(currentTime \- startTime \- totalPausedTime) / 1000

Szüneteltetéskor a currentTime helyett a pauseStartTime, a játék végén az endTime értékét használom. A játékidőt perc:másodperc formátumban jelenítem meg.

Az eredménylista megnyitásakor az időzítő leáll, a pause() rögzíti a szünet kezdetét. Bezárásakor a resume() hozzáadja a szünet időtartamát a totalPausedTime értékéhez, és az időzítő újraindul, ha a játék még nem ért véget.

### Adatbázis-kezelés és eredménylista

Az eredményeket a macilaci MySQL-adatbázis highscores táblájában tárolom. Az adatbázis-kapcsolatot JDBC segítségével hozom létre.

| Oszlop | Típus | Leírás |
| :---- | :---- | :---- |
| name | VARCHAR(255) | A játékos neve |
| score | INT | Az összegyűjtött kosarak száma |
| elapsed\_time | INT | A játékidő másodpercben |

A checkGameOver() ellenőrzi a megadott nevet. Nem üres név esetén meghívja a saveScore() metódust, amely az insertScore() segítségével menti az eredményt. A beszúráshoz PreparedStatement-et használok.

A getHighScores() lekérdezése:

```sql
SELECT * FROM highscores
ORDER BY score DESC, elapsed_time ASC LIMIT 10;
```

A rendezés pontszám szerint csökkenő, azonos pontszám esetén játékidő szerint növekvő sorrendben történik.

A lekérdezés eredményeit HighScore objektumokként tárolom, és JTable segítségével jelenítem meg.

Az adatbázis-kapcsolatot minden művelet után lezárom. SQLException esetén a program hibaüzenetet jelenít meg.

## Eseménykezelés

| Esemény | Eseménykezelő | Működés |
| :---- | :---- | :---- |
| A W billentyű lenyomása | KeyListener – keyTyped() | A játékos mozgatása felfelé. |
| Az A billentyű lenyomása | KeyListener – keyTyped() | A játékos mozgatása balra. |
| Az S billentyű lenyomása | KeyListener – keyTyped() | A játékos mozgatása lefelé. |
| A D billentyű lenyomása | KeyListener – keyTyped() | A játékos mozgatása jobbra. |
| Az időzítő eseménye (600 ms) | Timer – ActionListener | A vadőrök mozgatása, az észlelés ellenőrzése, a grafikus felület frissítése és a játék végének ellenőrzése. |
| Az "Új játék" menüpontra kattintás | ActionListener | A korábbi játék leállítása és új játék indítása. |
| A "Top 10 eredmény" menüpontra kattintás | ActionListener | A játék szüneteltetése, az eredmények lekérdezése és megjelenítése. Az ablak bezárása után a játék folytatása, ha még nem ért véget. |
| A játékablak bezárása | JFrame – EXIT\_ON\_CLOSE | A program leállítása. |

## Tesztelési terv

A fordítást követően a tesztek futtatása:

```bash
java -cp build/classes macilaci.Test
```

A program teszteléséhez külön Test osztályt használok, amely a játéklogika és a pályagenerálás működését ellenőrzi. A grafikus felület és az adatbázis működésének ellenőrzésére manuális tesztesetek szolgálnak.

### A játéklogika tesztelése

| Típus | Teszteset | Bemenet | Elvárt kimenet |
| ----- | ----- | ----- | ----- |
| Feketedoboz | Kezdeti játékállapot | Új GameModel objektum | 3 élet, 0 pont, a játékos a bejáratnál található. |
| Feketedoboz | Szabályos lépés | Mozgás üres mezőre | A játékos pozíciója megváltozik. |
| Feketedoboz | Akadályra lépés | Mozgás fára vagy hegyre | A játékos pozíciója nem változik. |
| Feketedoboz | Pályahatár átlépése | Mozgás a pályán kívülre | A játékos pozíciója nem változik. |
| Fehérdoboz | Mozgási időkorlát | Két lépés 200 ms-on belül | A második lépés sikertelen. |
| Feketedoboz | Kosár összegyűjtése | Mozgás kosarat tartalmazó mezőre észlelés nélkül | A pontszám eggyel nő, a mező üressé válik. |
| Feketedoboz | Vadőr mozgása | Járható mező a vadőr előtt | A vadőr egy mezőt lép az aktuális irányába. |
| Fehérdoboz | Vadőr irányváltása | Akadály vagy pályahatár a vadőr előtt | A mozgás iránya megfordul, a pozíció nem változik. |
| Fehérdoboz | Játékos észlelése | Játékos a vadőr mezőjén, előtte, mögötte vagy mellette | Csak azonos mezőn vagy a vadőr előtti mezőn történik észlelés. |
| Feketedoboz | Életvesztés | A vadőr észleli a játékost | Az életek száma eggyel csökken, a játékos visszakerül a bejárathoz, ha még van élete. |
| Feketedoboz | Pályaváltás | Az utolsó kosár összegyűjtése | Új pálya jön létre, a pontszám és a megmaradt életek megmaradnak. |
| Feketedoboz | Játék vége | Az utolsó élet elvesztése | A játék véget ér, a karakterek nem mozognak tovább, a játékidő nem növekszik. |
| Fehérdoboz | Szüneteltetés | A pause() metódus meghívása | A karakterek pozíciója és az eltelt játékidő nem változik. |
| Fehérdoboz | Játék folytatása | A resume() metódus meghívása szünet után | A játék folytatódik, a szünet időtartama nem számít bele a játékidőbe. |

### A pályagenerálás tesztelése

| Típus | Teszteset | Bemenet | Elvárt kimenet |
| ----- | ----- | ----- | ----- |
| Feketedoboz | Generált pálya mérete | Új pálya generálása | 10×12-es játéktábla. |
| Feketedoboz | Objektumok száma | Új pálya generálása | 12 fa, 8 hegy, 5 kosár és 3 vadőr. |
| Fehérdoboz | Bejárat ellenőrzése | Generált pálya | A bejárat üres, egyik járőrútvonal sem érinti. |
| Fehérdoboz | Járőrútvonalak ellenőrzése | Generált vadőrök | Az útvonalak legalább 4 mező hosszúak, és nem fedik egymást. |
| Fehérdoboz | Elérhető kosár | Olyan pálya, amelyen a kosárhoz vezet út | Az areBasketsReachable() visszatérési értéke true. |
| Fehérdoboz | Elzárt kosár | Akadályokkal elzárt kosár | Az areBasketsReachable() visszatérési értéke false. |
| Fehérdoboz | Áthaladás járőrútvonalon | Egy veszélyes mezőn át elérhető kosár | Az areBasketsReachable() visszatérési értéke true. |
| Fehérdoboz | Egymást követő veszélymezők | Csak két egymást követő veszélyes mezőn keresztül elérhető kosár | Az areBasketsReachable() visszatérési értéke false. |
| Fehérdoboz | Tartalékpálya | A createFallbackBoard() és createFallbackRangers() meghívása | Megfelelő számú objektum és vadőr, elérhető kosarak. |

A véletlenszerű pályagenerálás ellenőrzéséhez 100 pályát generálok, és mindegyiken megvizsgálom a generálási feltételek teljesülését.

### Manuális tesztelés

| Típus | Teszteset | Bemenet | Elvárt kimenet |
| ----- | ----- | ----- | ----- |
| Feketedoboz | Irányítás | WASD billentyűk | A játékos a megfelelő irányba mozog. |
| Feketedoboz | Információs sáv | Kosár felvétele, életvesztés, idő múlása | A kijelzett értékek frissülnek. |
| Feketedoboz | Új játék | Az "Új játék" menüpont kiválasztása | Új pálya, 3 élet, 0 pont, újrainduló időszámítás. |
| Feketedoboz | Eredmény mentése | Játék vége, érvényes név megadása | Az eredmény bekerül az adatbázisba. |
| Feketedoboz | Üres név | Játék vége, üres név megadása vagy megszakítás | Nem történik mentés. |
| Feketedoboz | Eredménylista | A "Top 10 eredmény" menüpont kiválasztása | Legfeljebb 10 eredmény jelenik meg pontszám szerint csökkenő sorrendben. |
| Feketedoboz | Azonos pontszám | Két azonos pontszámú, eltérő játékidejű eredmény | A rövidebb játékidővel rendelkező eredmény kerül előrébb. |
| Feketedoboz | Szüneteltetés | Az eredménylista megnyitása, majd bezárása | A játék szünetel, majd folytatódik, ha még nem ért véget. |
| Feketedoboz | Adatbázishiba | Mentés vagy lekérdezés elérhetetlen adatbázis esetén | A program hibaüzenetet jelenít meg. |
