# Synonyms

Java riesenie zadania, ktore rozhoduje, ci su dve slova synonymami podla zadanych pravidiel:

- priame synonyma zo vstupu
- nezavislost od poradia
- tranzitivita
- ignorovanie velkosti pismen

Program po spusteni ponukne 2 rezimy:

- nacitanie vstupu zo suboru
- rucne zadanie dvojic slov do konzoly ukoncene prikazom `COMMAND_END`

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

Po vybere moznosti `2` program funguje v dvoch krokoch:

- najprv zadavas synonymicke dvojice vo formate `slovo1 slovo2`
- potom zadavas dvojice slov, ktore chces vyhodnotit

Kazdu cast ukoncis samostatnym riadkom `COMMAND_END`.

Program akceptuje aj bezny preklep `COMMANDPEND`, aby sa interaktivny rezim zbytocne nezasekol.

Priklad:

```text
Vyber rezim:
1 - nacitat vstup zo suboru
2 - zadat vstup rucne v konzole
2
big large
large huge
small little
COMMAND_END
big huge
apple peach
same SAME
COMMAND_END
Vyhodnotenie:
synonyms
different
synonyms
```

Program v tomto rezime neocakava cisla ako `T`, `N` alebo `Q`.

Ak zadas riadok v zlom formate, program ho preskoci a vypise upozornenie.

## Povodny format zadania

Ak chces pouzit povodny format vstupu zo zadania:

- pouzi rezim `1`
- vyber `.txt` subor, napr. [input.txt](/Users/karolslachta/developmnet/Java_interview_synonyms/input.txt)

Priklad vstupu v subore:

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
