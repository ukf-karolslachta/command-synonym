# Synonyms

Java riesenie zadania, ktore rozhoduje, ci su dve slova synonymami podla zadanych pravidiel:

- priame synonyma zo vstupu
- nezavislost od poradia
- tranzitivita
- ignorovanie velkosti pismen

Program po spusteni ponukne 2 rezimy:

- nacitanie vstupu zo suboru
- rucne zadanie vstupu do konzoly ukoncene prikazom `COMMAND_END`

## Struktura projektu

- `src/App.java` - hlavna implementacia
- `bin/` - skompilovane `.class` subory

## Kompilacia

```bash
javac --release 17 -d bin src/App.java
```

## Spustenie

```bash
java -cp bin App
```

Po spusteni si vyberies:

- `1` pre nacitanie vstupu zo suboru
- `2` pre rucne zadanie vstupu do konzoly

## Rezim subor

Program vypise dostupne `.txt` subory v projekte a potom si pyta nazov suboru.

Priklad:

```text
Vyber rezim:
1 - nacitat vstup zo suboru
2 - zadat vstup rucne v konzole
1
input.txt
```

V projekte je pripraveny aj ukazkovy subor [input.txt](/Users/karolslachta/developmnet/Java_interview_synonyms/input.txt).

## Interaktivny rezim

Po vybere moznosti `2` zadavas cely vstup v povodnom formate zadania. Ked skoncis, na samostatny riadok napises `COMMAND_END`.

Priklad:

```text
Vyber rezim:
1 - nacitat vstup zo suboru
2 - zadat vstup rucne v konzole
2
2
4
big large
large huge
small little
apple banana
6
same same
big huge
huge big
apple peach
big tall
peach PEACH
5
wood FORest
meadoW PrAirIe
WOOD Lumber
lumber forest
lumber forest
2
wood LUMBER
mEADOw fire
COMMAND_END
```

## Poznamka

Ak chces stale pouzit presmerovanie zo suboru bez menu, to uz tato verzia programu nerobi. Vstup sa teraz vybera interaktivne po starte.

## Priklad

Vstup:

```text
2
4
big large
large huge
small little
apple banana
6
same same
big huge
huge big
apple peach
big tall
peach PEACH
5
wood FORest
meadoW PrAirIe
WOOD Lumber
lumber forest
lumber forest
2
wood LUMBER
mEADOw fire
```

Vystup:

```text
synonyms
synonyms
synonyms
different
different
synonyms
synonyms
different
```

## Poznamka k rieseniu

Implementacia pouziva datovu strukturu `Union-Find` (`Disjoint Set Union`), kde sa kazde slovo najprv normalizuje na lowercase. Tym sa jednoducho pokryju aj pravidla pre:

- case-insensitive porovnavanie
- nepriame synonyma
- symetriu vztahu
