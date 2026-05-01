# PawnToKing - Šahovski Trener

PawnToKing je Android aplikacija namenjena učenju i usavršavanju šaha, sa posebnim fokusom na interaktivno rešavanje pozicija i učenje teorije uz pomoć Stockfish engine-a.

## Trenutni Status Projekta

### Implementirani Moduli:
1.  **Osnovna Matiranja:** Interaktivne lekcije i vežbe za matiranje kraljem i damom, topovima (lestvica) itd.
2.  **Završnice (Novo!):** Napredni modul za vežbanje teorijskih završnica iz realnih partija protiv Stockfish-a.
    *   **Pešačke završnice**
    *   **Topovske završnice**
    *   **Dama protiv topa**
    *   **Lovac protiv skakača**
    *   **Top i lovac protiv topa**
    *   **Dva lovca protiv lovca i skakača**

### Ključne Funkcionalnosti:
*   **Stockfish Integracija:** Ugrađen Stockfish engine za analizu poteza i igru protiv korisnika.
*   **Real-time Evaluacija:** Prikaz trenutne prednosti u centipešacima ili udaljenosti do mata (npr. +2.5, M4).
*   **Detekcija Grešaka:** Aplikacija prepoznaje grube previde i obaveštava korisnika ako je izgubio prednost.
*   **Vizuelna Pomoć:** Automatsko iscrtavanje zelenih strelica koje sugerišu bolji potez u slučaju greške.
*   **Dinamika Table:** Podrška za okretanje table (flip) u zavisnosti od toga koja strana je na potezu u vežbi.
*   **Metapodaci:** Prikaz informacija o igračima i partijama iz kojih su pozicije preuzete.

## Tehnologije
*   **Kotlin & Jetpack Compose:** Moderna Android arhitektura i UI.
*   **Stockfish Engine:** Lokalno integrisan putem JNI (`libstockfish.so`).
*   **Room Database:** Perzistencija lekcija i napretka.
*   **Kotlin Serialization:** Efikasno čitanje JSON podataka o pozicijama.

## Plan za dalje (Roadmap)

### 1. Gamifikacija i Korisnički Sistem
- [ ] **Sistem naloga:** Podrška za više lokalnih profila na jednom uređaju.
- [ ] **Rangiranje (Ranks):** Sistem napredovanja kroz nivoe (npr. Početnik -> Majstorski kandidat -> Velemajstor).
- [ ] **Sistem poena:** Dobijanje poena za tačno rešene lekcije i pobede protiv Stockfish-a.

### 2. Teorija i Edukacija
- [ ] **Modul Teorija:** Dodavanje tekstualnih i dijagramskih objašnjenja za karakteristične pozicije (npr. Lucena, Philidor, opozicija).
- [ ] **Vodič za korišćenje:** Kratak tutorijal o tome kako koristiti funkcije aplikacije (evaluacija, strelice, navigacija).

### 3. Podešavanja (Settings)
- [ ] **Metode pomeranja figura:** Izbor između "drag & drop" i "click to move" (izbor početnog pa krajnjeg polja).
- [ ] **Teme:** Svetla, tamna i sistemska tema.
- [ ] **Prilagođavanje table:** Izbor boja polja i stila figura.

### 4. UI/UX Poliranje
- [ ] **Welcome Screen (Splash):** Moderni uvodni ekran dok se aplikacija i engine učitavaju.
- [ ] **Undo sistem:** Mogućnost vraćanja poteza u slobodnoj vežbi.
- [ ] **Cross-promotion:** Sekcija za promociju ostalih aplikacija iz portfolija.

### 5. Napredne Funkcije
- [ ] **Analiza partija:** Mogućnost uvoza/izvoza PGN fajlova.
- [ ] **Mod za analizu:** Slobodno istraživanje pozicije uz live Stockfish evaluaciju.
- [ ] **Višejezična podrška:** Lokalizacija na engleski i druge jezike.
