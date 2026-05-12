package com.example.projet_mobile.game

object MatchManager {
    var mode: GameMode = GameMode.SOLO

    var jeuxSelectionnes: MutableList<GameType> = mutableListOf()
    var indexJeuCourant: Int = 0

    var scoreLocalTotal: Int = 0
    var scoreDistantTotal: Int = 0

    var scoreJeuLocal: Int = 0
    var scoreJeuDistant: Int = 0

    var jeuLocalTermine: Boolean = false
    var jeuDistantTermine: Boolean = false

    fun initialiserSolo() {
        mode = GameMode.SOLO
        jeuxSelectionnes = mutableListOf(GameType.ANGLE)
        indexJeuCourant = 0
        scoreLocalTotal = 0
        scoreDistantTotal = 0
        reinitialiserEtatJeu()
    }

    fun initialiserMultiAvecUnJeu() {
        mode = GameMode.MULTI
        jeuxSelectionnes = mutableListOf(GameType.ANGLE)
        indexJeuCourant = 0
        scoreLocalTotal = 0
        scoreDistantTotal = 0
        reinitialiserEtatJeu()
    }

    fun reinitialiserEtatJeu() {
        scoreJeuLocal = 0
        scoreJeuDistant = 0
        jeuLocalTermine = false
        jeuDistantTermine = false
    }

    fun jeuCourant(): GameType? {
        return jeuxSelectionnes.getOrNull(indexJeuCourant)
    }

    fun passerAuJeuSuivant(): Boolean {
        indexJeuCourant++
        reinitialiserEtatJeu()
        return indexJeuCourant < jeuxSelectionnes.size
    }
}