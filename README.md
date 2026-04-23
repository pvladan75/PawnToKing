# PawnToKing - Android Chess Education App

## Status Projekta (23. April 2026.)
Aplikacija je u fazi funkcionalnog prototipa sa implementiranom "Clean Architecture" strukturom, Room bazom podataka i Jetpack Compose UI slojem.

### Realizovane funkcionalnosti:
- **Šahovski Engine**: Osnovna pravila kretanja, provera šaha i mata, FEN parser.
- **AI Protivnik**: Integrisan Minimax bot (depth 3) sa alfa-beta rezanjem za "Free Play" nivoe.
- **Sistem Lekcija (Decision Trees)**: Implementiran `LessonStateManager` koji koristi JSON stabla odlučivanja za interaktivne lekcije sa povratnim informacijama o greškama.
- **Baza Podataka (Room)**: Entiteti za Module, Nivoe i Progres. Automatska sinhronizacija iz JSON-a u `assets`.
- **UI/UX**: 
    - Dinamička šahovska tabla sa koordinatama.
    - Drag-and-Drop mehanika za pomeranje figura.
    - Vizuelno unapređene vektorske figure (uvežene iz BrainTrainer projekta).
    - Navigacija između izbora modula i igre.
- **Generisanje Podataka**: Python skripta sa Stockfish-om za generisanje 30 KRK (King+Rook vs King) pozicija.

### Tehnička Konfiguracija (Važno za sutra):
- **SDK**: Compile/Target 36.
- **Kotlin**: 2.1.0 (Built-in AGP support).
- **Gradle**: 9.3.1.
- **Fix primenjen**: `android.disallowKotlinSourceSets=false` u `gradle.properties` (zbog KSP 2.x i Room-a).
- **Logovanje**: Ključni procesi (FEN, UI, Load) su na `Log.e` (crvena boja) radi lakše dijagnostike na hardverskom uređaju.

### Mogući Dalji Koraci:
1. **Poboljšanje AI bota**: Povećanje dubine pretrage i optimizacija heuristike.
2. **Novi Edukativni Moduli**: Generisanje pozicija za "Mat sa dva lovca", "Viljuške", "Vezivanja".
3. **Zvučni Efekti**: Dodavanje zvuka pri povlačenju poteza i matu.
4. **Sistem Progresa**: Vizuelni prikaz zvezdica i otključavanje novih modula nakon završenih vežbi.
5. **Analiza Partije**: Integracija Stockfish-a direktno u Android aplikaciju (opciono/kompleksnije).

---
**Instrukcija za sutra:** Proveriti `Logcat` za tagove `ChessEngine` i `LessonVM` kako bi se potvrdilo da li su pozicije u novoj KRK vežbaonici savršeno sinhronizovane. Početi od implementacije sistema nagrađivanja (zvezdice) u Room bazi.
