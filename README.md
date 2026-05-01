# PawnToKing - Šahovski Trener

PawnToKing je moderna Android aplikacija namenjena učenju i usavršavanju šaha, sa posebnim fokusom na interaktivno rešavanje pozicija i učenje teorije uz pomoć Stockfish engine-a.

## Ključne Karakteristike (Implementirano)
- **Stockfish 17 Integration:** Najnoviji svetski šahovski engine integrisan preko JNI bridge-a, spreman za Android 15 (16KB page size support).
- **Gamifikacija:** Sistem lokalnih naloga sa sakupljanjem poena i napredovanjem kroz šahovske rangove (od Početnika do Velemajstora).
- **Podešavanja (Settings):** Potpuna personalizacija teme (Svetla/Tamna), boja table i načina pomeranja figura.
- **Dva načina interakcije:** Podrška za 'Drag & Drop' i 'Click to Move' sisteme pomeranja.
- **Vodič za korišćenje:** Detaljna uputstva unutar aplikacije za nove korisnike.
- **Splash Screen:** Profesionalni uvodni ekran koji sakriva proces učitavanja engine-a i baze podataka.

## Tehnologije
- **Jetpack Compose:** Za moderan i responzivan UI.
- **Stockfish 17 (C++):** Za analizu pozicija u realnom vremenu.
- **JNI (Java Native Interface):** Za brzu komunikaciju između Kotlin-a i C++ engine-a.
- **Room Database:** Za čuvanje lekcija, korisnika i napretka.
- **Jetpack DataStore:** Za trajno čuvanje korisničkih podešavanja.
- **Kotlin Coroutines & Flow:** Za asinhroni rad i reaktivno osvežavanje UI-ja.

## Plan za dalje (Roadmap)
### 1. Edukacija i Sadržaj
- [ ] **Modul Teorija:** Dodavanje tekstualnih i dijagramskih objašnjenja za karakteristične pozicije (npr. Lucena, Philidor, opozicija).
- [ ] **Napredne lekcije:** Proširivanje baze taktičkih motiva i otvaranja.

### 2. Analiza Partija
- [ ] **PGN Podrška:** Mogućnost uvoza i izvoza partija u standardnom formatu.
- [ ] **Mod za analizu:** Slobodno istraživanje pozicije uz live Stockfish evaluaciju.

### 3. UI/UX Poliranje
- [ ] **Undo sistem:** Mogućnost vraćanja poteza tokom vežbanja.
- [ ] **Animacije:** Glatkiji prelazi između ekrana i animacije figura.
- [ ] **Multi-language:** Lokalizacija na engleski jezik.
