# PawnToKing ♟️

PawnToKing je Android aplikacija za učenje šaha, fokusirana na interaktivno savladavanje osnovnih matiranja i šahovske teorije.

## Trenutne Funkcionalnosti

- **Modul: Osnovna Matiranja**
  - **Mat sa dva topa (Lestvica)**: Teorija i praktična vežba.
  - **Mat Damom i Kraljem**: Detaljna interaktivna lekcija sa vizuelnim objašnjenjima (strelice i polja) i korak-po-korak navođenjem.
- **Practice Mode (Vežba protiv Stockfish-a)**
  - Integrisan **Stockfish 16.1** engine koji radi lokalno na uređaju.
  - Generisane pozicije za vežbu mata damom (20+ pozicija sa matom u 4-12 poteza).
  - Korisnik igra belim figurama, dok Stockfish brani crnog kralja najbolje što može.
- **Interaktivna Tabla**
  - Podrška za legalne poteze, promociju pešaka, rokadu i en passant.
  - Vizuelni feedback za mat i pat stanja.

## Tehnologije

- **Jezik**: Kotlin
- **UI**: Jetpack Compose
- **Baza podataka**: Room (za praćenje napretka i konfiguraciju lekcija)
- **Engine**: Stockfish (C++ integrisan preko JNI-a)
- **Arhitektura**: MVVM (ViewModel, Repository, Domain logic)

## Plan za dalje

- [ ] Welcome Screen i onboarding korisnika.
- [ ] Gamifikacija: Sistem poena, nivoa i otključavanja novih lekcija.
- [ ] Dodatne lekcije: Mat topom, mat sa dva lovca, osnovna otvaranja.
- [ ] Poboljšanje vizuelnog identiteta i animacija.

---
*Projekat je u aktivnom razvoju.*
