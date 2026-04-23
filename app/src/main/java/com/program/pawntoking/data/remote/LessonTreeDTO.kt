package com.program.pawntoking.data.remote

import kotlinx.serialization.Serializable

/**
 * Predstavlja celokupno stablo odluka za jednu šahovsku lekciju.
 */
@Serializable
data class LessonTreeDTO(
    /**
     * Mapa čvorova stabla, gde je ključ jedinstveni identifikator stanja table (stateId).
     */
    val nodes: Map<String, LessonNodeDTO>
)

/**
 * Predstavlja pojedinačni čvor u stablu lekcije (jedno stanje table).
 */
@Serializable
data class LessonNodeDTO(
    /**
     * FEN reprezentacija pozicije na tabli u ovom čvoru.
     */
    val fen: String,
    /**
     * Indikator da li je ovo završni čvor lekcije (npr. mat ili kraj vežbe).
     */
    val isEndpoint: Boolean,
    /**
     * Mapa ispravnih poteza koje korisnik može odigrati.
     * Ključ je potez u standardnoj notaciji (npr. "e2e4"), a vrednost je tranzicija u sledeće stanje.
     */
    val validMoves: Map<String, MoveTransitionDTO>,
    /**
     * Mapa očekivanih grešaka koje korisnik može napraviti.
     * Ključ je pogrešan potez, a vrednost je poruka/savet koji se prikazuje korisniku.
     */
    val expectedMistakes: Map<String, String>
)

/**
 * Predstavlja prelaz iz jednog stanja lekcije u drugo nakon ispravnog poteza korisnika.
 */
@Serializable
data class MoveTransitionDTO(
    /**
     * Opcioni odgovor motora (AI) koji se izvršava odmah nakon korisnikovog poteza.
     */
    val engineResponse: String? = null,
    /**
     * ID sledećeg čvora (stanja) u stablu nakon što se odigraju korisnikov potez i opcioni engineResponse.
     */
    val nextStateId: String
)
