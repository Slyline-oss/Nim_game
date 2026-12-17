# Nim Game / Nima spēle

[English](#english) · [Latviešu](#latviešu)

---

## English

A match-splitting game against a computer that never makes a mistake. Made as a university project at RTU.

### Rules

- The game starts with one pile of **6–30 matches**. You choose who moves first.
- On your turn, pick one pile and **split it into two piles of different sizes**. For example, 7 can become 6+1, 5+2 or 4+3, but 6 can't become 3+3.
- Piles of 1 or 2 matches can't be split.
- **The player who can't make a move loses.**

These are the rules of *Grundy's game*, a variant of Nim.

### How the computer plays

1. **It builds the game graph.** Starting from the first pile, the app generates every position that can be reached, using a breadth-first search (`GraphBuildService`). A position is a sorted list of piles, and identical positions reached in different ways are stored once, using a hash map. Every move adds exactly one pile, so the number of piles also tells whose turn it is.
2. **It scores the positions with minimax** (`MiniMax`):
   - A position with no moves left is lost for the player who has to move. It scores **+1** if the human is stuck (the computer wins) and **−1** if the computer is stuck.
   - A position where it's the computer's turn takes the **highest** score of its next positions. A position where it's your turn takes the **lowest**.
   - Each position is scored once, even if it can be reached in several ways.
3. **It moves.** On its turn the computer picks the next position with the highest score. If it can win, it will.

With 14 matches the game has 132 positions and is solved in a few milliseconds. With 30 matches it has 5,597 positions and takes about 20 ms. The tests check the minimax result against Sprague–Grundy theory, an independent mathematical solution of the game.

### Running the game

#### With Docker (recommended)

You only need [Docker](https://www.docker.com/).

```bash
docker build -t nims-spele .
docker run --rm -p 8081:8081 nims-spele
```

Open **http://localhost:8081** in your browser. Stop the game with `Ctrl+C`.

The first build takes a few minutes because it downloads Maven dependencies and Node.js. Later builds are faster.

#### Without Docker

You need **Java 17 or newer**.

```bash
./mvnw spring-boot:run        # macOS / Linux
mvnw.cmd spring-boot:run      # Windows
```

Then open **http://localhost:8081**. You can also open the project in IntelliJ IDEA and run `NimsSpeleApplication`.

#### Tests

```bash
./mvnw test
```

### Technologies

Java 17, Spring Boot 3, Vaadin 24 (the web UI is written in Java), JUnit 5, Docker.

### Project structure

| File | Purpose |
|---|---|
| `services/GraphBuildService.java` | Game rules and building the game graph |
| `services/GraphNode.java` | One position: piles, whose turn it is, score |
| `services/Level.java` | Whose turn it is: `MAX` = computer, `MIN` = human |
| `miniMax/MiniMax.java` | Minimax scoring and choosing the computer's move |
| `controllers/NimsViewController.java` | Connects the UI to the algorithm |
| `views/NimsView.java` | Web interface |

---

## Latviešu

Sērkociņu dalīšanas spēle pret datoru, kas nekļūdās. Izstrādāta kā studiju projekts RTU.

### Noteikumi

- Spēle sākas ar vienu kaudzi, kurā ir **6–30 sērkociņi**. Jūs izvēlaties, kurš sāk.
- Savā gājienā izvēlieties vienu kaudzi un **sadaliet to divās dažāda lieluma kaudzēs**. Piemēram, 7 var sadalīt 6+1, 5+2 vai 4+3, bet 6 nevar sadalīt 3+3.
- Kaudzes ar 1 vai 2 sērkociņiem sadalīt nevar.
- **Zaudē spēlētājs, kurš vairs nevar izdarīt gājienu.**

Tie ir *Grandija spēles* (Grundy's game) noteikumi. Tā ir viens no Nima spēles variantiem.

### Kā spēlē dators

1. **Izveido spēles grafu.** Sākot no pirmās kaudzes, programma ar meklēšanu plašumā (`GraphBuildService`) izveido visas iespējamās pozīcijas. Pozīcija ir sakārtots kaudžu saraksts. Vienādas pozīcijas, kas sasniegtas dažādos veidos, tiek saglabātas tikai vienreiz, izmantojot jaucējtabulu (hash map). Katrs gājiens pievieno tieši vienu kaudzi, tāpēc no kaudžu skaita var noteikt arī to, kura gājiens ir.
2. **Novērtē pozīcijas ar minimaksa algoritmu** (`MiniMax`):
   - Pozīcija bez gājieniem ir zaudēta tam, kuram jāizdara gājiens. Tās vērtība ir **+1**, ja gājienu nevar izdarīt cilvēks (uzvar dators), un **−1**, ja gājienu nevar izdarīt dators.
   - Ja ir datora gājiens, pozīcija iegūst **lielāko** no nākamo pozīciju vērtībām. Ja ir jūsu gājiens, tā iegūst **mazāko**.
   - Katra pozīcija tiek novērtēta tikai vienreiz, pat ja to var sasniegt vairākos veidos.
3. **Izdara gājienu.** Savā gājienā dators izvēlas nākamo pozīciju ar lielāko vērtību. Ja dators var uzvarēt, tas uzvarēs.

Ar 14 sērkociņiem spēlē ir 132 pozīcijas, un tā tiek atrisināta dažās milisekundēs. Ar 30 sērkociņiem ir 5597 pozīcijas, un tas aizņem aptuveni 20 ms. Testi salīdzina minimaksa rezultātu ar Šprāga–Grandija teoriju, kas ir neatkarīgs matemātisks šīs spēles atrisinājums.

### Spēles palaišana

#### Ar Docker (ieteicams)

Nepieciešams tikai [Docker](https://www.docker.com/).

```bash
docker build -t nims-spele .
docker run --rm -p 8081:8081 nims-spele
```

Atveriet pārlūkā **http://localhost:8081**. Spēli aptur ar `Ctrl+C`.

Pirmā būvēšana aizņem dažas minūtes, jo tiek lejupielādētas Maven atkarības un Node.js. Nākamās būvēšanas ir ātrākas.

#### Bez Docker

Nepieciešama **Java 17 vai jaunāka**.

```bash
./mvnw spring-boot:run        # macOS / Linux
mvnw.cmd spring-boot:run      # Windows
```

Pēc tam atveriet **http://localhost:8081**. Projektu var arī atvērt IntelliJ IDEA un palaist `NimsSpeleApplication`.

#### Testi

```bash
./mvnw test
```

### Tehnoloģijas

Java 17, Spring Boot 3, Vaadin 24 (tīmekļa saskarne rakstīta Java valodā), JUnit 5, Docker.

### Projekta struktūra

| Fails | Nozīme |
|---|---|
| `services/GraphBuildService.java` | Spēles noteikumi un spēles grafa izveide |
| `services/GraphNode.java` | Viena pozīcija: kaudzes, kura gājiens, vērtība |
| `services/Level.java` | Kura gājiens: `MAX` = dators, `MIN` = cilvēks |
| `miniMax/MiniMax.java` | Minimaksa novērtēšana un datora gājiena izvēle |
| `controllers/NimsViewController.java` | Savieno saskarni ar algoritmu |
| `views/NimsView.java` | Tīmekļa saskarne |
