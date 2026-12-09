public class StatistiquesJeuDeLaVie {
    private Grille grille;
    private int generationCourante;
    private int nombreCellulesVivantes;
    private int naissances;
    private int morts;
    private int cellulesVivantesTotales;

    private boolean[][] etatPrecedent;

    public StatistiquesJeuDeLaVie(Grille grille) {
        this.grille = grille;
        this.generationCourante = 0;
        this.nombreCellulesVivantes = compterCellulesVivantes();
        this.cellulesVivantesTotales = this.nombreCellulesVivantes;
        this.etatPrecedent = new boolean[grille.getHauteur()][grille.getLargeur()];
        sauvegarderEtatPrecedent();
    }

    // Nouveau constructeur pour les chargements de fichiers
    public StatistiquesJeuDeLaVie(Grille grille, boolean initialiserEtatVide) {
        this.grille = grille;
        this.generationCourante = 0;
        this.nombreCellulesVivantes = compterCellulesVivantes();
        this.cellulesVivantesTotales = this.nombreCellulesVivantes;
        this.etatPrecedent = new boolean[grille.getHauteur()][grille.getLargeur()];
        
        if (initialiserEtatVide) {
            // Initialiser l'état précédent comme vide (toutes cellules mortes)
            // Cela permettra de compter les cellules vivantes actuelles comme des naissances
            initialiserEtatPrecedentVide();
        } else {
            sauvegarderEtatPrecedent();
        }
    }

    // Méthode pour réinitialiser après un chargement
    public void reinitialiserApresChargement() {
        this.generationCourante = 0;
        this.naissances = 0;
        this.morts = 0;
        this.nombreCellulesVivantes = compterCellulesVivantes();
        this.cellulesVivantesTotales = this.nombreCellulesVivantes;
        
        // Redimensionner etatPrecedent si nécessaire (en cas de changement de taille)
        if (etatPrecedent.length != grille.getHauteur() || 
            etatPrecedent[0].length != grille.getLargeur()) {
            etatPrecedent = new boolean[grille.getHauteur()][grille.getLargeur()];
        }
        
        // Initialiser l'état précédent comme vide pour que les cellules actuelles
        // soient comptées comme des naissances au prochain pas
        initialiserEtatPrecedentVide();
    }

    // Nouvelle méthode pour initialiser l'état précédent comme vide
    private void initialiserEtatPrecedentVide() {
        for (int i = 0; i < grille.getHauteur(); i++) {
            for (int j = 0; j < grille.getLargeur(); j++) {
                etatPrecedent[i][j] = false; // Toutes les cellules étaient mortes
            }
        }
    }

    public void mettreAJourStatistiques() {
        int vivantes = 0;
        int nouvellesNaissances = 0;
        int nouveauxMorts = 0;

        for (int i = 0; i < grille.getHauteur(); i++) {
            for (int j = 0; j < grille.getLargeur(); j++) {
                Cellule cellule = grille.getCellule(i, j);
                boolean vivant = cellule.estVivant();

                if (vivant) vivantes++;

                // Comparaison avec l'état précédent
                if (vivant && !etatPrecedent[i][j]) nouvellesNaissances++;
                else if (!vivant && etatPrecedent[i][j]) nouveauxMorts++;
            }
        }

        this.nombreCellulesVivantes = vivantes;
        this.naissances = nouvellesNaissances;
        this.morts = nouveauxMorts;
        this.cellulesVivantesTotales += vivantes;
        this.generationCourante++;

        sauvegarderEtatPrecedent();
    }

    // Nouvelle méthode helper pour compter les cellules vivantes
    private int compterCellulesVivantes() {
        int vivantes = 0;
        for (int i = 0; i < grille.getHauteur(); i++) {
            for (int j = 0; j < grille.getLargeur(); j++) {
                if (grille.getCellule(i, j).estVivant()) {
                    vivantes++;
                }
            }
        }
        return vivantes;
    }

    private void sauvegarderEtatPrecedent() {
        for (int i = 0; i < grille.getHauteur(); i++) {
            for (int j = 0; j < grille.getLargeur(); j++) {
                etatPrecedent[i][j] = grille.getCellule(i, j).estVivant();
            }
        }
    }

    // Getters
    public int getNaissances() { return naissances; }
    public int getMorts() { return morts; }
    
    public double getMoyenneVivantes() {
        int tailleTotale = grille.getHauteur() * grille.getLargeur();
        return tailleTotale == 0 ? 0 : ((double) nombreCellulesVivantes / tailleTotale) * 100.0;
    }

    public int getGenerationCourante() {
        return generationCourante;
    }
    
    public int getNombreCellulesVivantes() {
        return nombreCellulesVivantes;
    }
}