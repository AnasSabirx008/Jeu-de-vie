import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

/**
 * GUI du projet
 */
public class JeuDeLaVieGUI extends JFrame {

    // dim par défaut, TODO : rendre ça customisable
    private int HAUTEUR;
    private int LARGEUR;
    private Types TYPE;
    private int DELAI; // tps en ms entre les updates, TODO :  a custom ?

    private Grille grille;
    private CelluleBouton[][] boutons;
    private Timer timer;
    private boolean enCours = false;

    // Pour la fonctionnalité pas à pas
    private List<Grille> historique = new ArrayList<>();
    private int positionHistorique = -1;

    // Ajout des statistiques
    private StatistiquesJeuDeLaVie stats;
    private JLabel labelGeneration;
    private JLabel labelVivantes;
    private JLabel labelNaissances;
    private JLabel labelMorts;
    private JLabel labelMoyenne;
    private JLabel labelTailleGrille;

    private JButton demarrer, arreter, reset, quitter;
    private JButton pasAvant, pasArriere; // Boutons pour avancer et reculer pas à pas
    private JToggleButton torique;
    private JToggleButton afficher_grille;
    private JButton changerCouleurCelluleVivante;
    private JButton changerCouleurCelluleMorte;
    private ImageIcon iconeParametre;
    private JButton boutonConfig;
    // Nouveaux boutons pour les fonctionnalités ajoutées
    private JButton sauvegarder, charger, modeEducatif;
    // Nouveau bouton pour agrandir la grille
    private JButton agrandirGrille;
    // Bouton pour réduire la grille
    private JButton reduireGrille;

    private Map<String, Boolean> cellulesInfinies = new HashMap<>();
    private int offsetX = 0;
    private int offsetY = 0;


    /**
     * Constructeur principal
     */
    public JeuDeLaVieGUI(int HAUTEURR, int LARGEURR, int DELAI, Types TYPEE) {
        super("Jeu de la Vie"); // titre

        this.HAUTEUR = HAUTEURR;
        this.LARGEUR = LARGEURR;
        this.DELAI = DELAI;
        this.TYPE = TYPEE;

        if (this.TYPE == Types.ALEA) {
            this.grille = Configuration.gAlea(LARGEUR, HAUTEUR, 0.3);
        } else if (this.TYPE == Types.CANNON) {
            this.grille = Configuration.gCannon(HAUTEUR, LARGEUR);
            this.HAUTEUR = 30;
            this.LARGEUR = 60;
        } else if (this.TYPE == Types.PLANNEUR) {
            this.grille = Configuration.gPlanneur(HAUTEUR, LARGEUR);
        }

        ajouterHistorique();
        initialiserGrilleInfinie();


        // Initialiser les statistiques
        this.stats = new StatistiquesJeuDeLaVie(grille);

        JPanel panneau = new JPanel(new BorderLayout());

        // Panneau pour les contrôles principaux
        JPanel controles = new JPanel(); // pour les boutons
        torique = new JToggleButton("Grille Torique: Non");
        torique.addActionListener(e -> {
            grille.setEstTorrique(torique.isSelected());
            torique.setText("Grille Torique: " + (torique.isSelected() ? "Oui" : "Non"));
        });

        iconeParametre = new ImageIcon(getClass().getResource("settings.png"));
        Image imageRedim = iconeParametre.getImage().getScaledInstance(25, 25, Image.SCALE_SMOOTH);
        ImageIcon iconeRedimensionnee = new ImageIcon(imageRedim);
        boutonConfig = new JButton(iconeRedimensionnee);
        boutonConfig.setFocusPainted(false);

        boutonConfig.addActionListener(e -> {
            // Création du popup
            JDialog config = new StarterMenu(this);
        });

        demarrer = new JButton("Démarrer");
        demarrer.addActionListener(e -> {
            enCours = true;
            timer.start();
            actualiserControles();
        });

        arreter = new JButton("Arrêter");
        arreter.addActionListener(e -> {
            enCours = false;
            timer.stop();
            actualiserControles();
        });
        arreter.setEnabled(false);

        reset = new JButton("Réinitialiser");
        reset.addActionListener(e -> {
            if (enCours) {
                timer.stop();
                enCours = false;
            }
            if (this.TYPE == Types.ALEA) {
                this.grille = Configuration.gAlea(LARGEUR, HAUTEUR, 0.3);
            } else if (this.TYPE == Types.CANNON) {
                this.grille = Configuration.gCannon(HAUTEUR, LARGEUR);
            } else if (this.TYPE == Types.PLANNEUR) {
                this.grille = Configuration.gPlanneur(HAUTEUR, LARGEUR);
            }
            // Réinitialiser les statistiques
            initialiserGrilleInfinie();
            this.stats = new StatistiquesJeuDeLaVie(grille);
            grille.setEstTorrique(torique.isSelected());
            actualiserGrille();
            actualiserStatistiques();
            actualiserControles();
        });

        // Nouveau bouton pour agrandir la grille
        agrandirGrille = new JButton("Agrandir Grille (+1)");
        agrandirGrille.addActionListener(e -> {
            if (!enCours) {
                agrandirGrilleAction();
            }
        });

        // Nouveau bouton pour réduire la grille
        reduireGrille = new JButton("Réduire Grille (-1)");
        reduireGrille.addActionListener(e -> {
            if (!enCours) {
                reduireGrilleAction();
            }
        });


        // Nouveaux boutons pour la gestion de fichiers
        sauvegarder = new JButton("Sauvegarder");
        sauvegarder.addActionListener(e -> {
            boolean succes = GestionFichiers.sauvegarderGrille(grille, this);
            if (succes) {
                JOptionPane.showMessageDialog(this, "Configuration sauvegardée avec succès!",
                        "Sauvegarde", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        charger = new JButton("Charger");
        charger.addActionListener(e -> {
            if (enCours) {
                timer.stop();
                enCours = false;
            }

            Grille nouvelleGrille = GestionFichiers.chargerGrille(this);
            if (nouvelleGrille != null) {
                // Mettre à jour les dimensions si nécessaire
                if (nouvelleGrille.getHauteur() != HAUTEUR || nouvelleGrille.getLargeur() != LARGEUR) {
                    HAUTEUR = nouvelleGrille.getHauteur();
                    LARGEUR = nouvelleGrille.getLargeur();

                    // Recréer l'interface avec les nouvelles dimensions
                    recreerInterface(nouvelleGrille);
                } else {
                    // Juste mettre à jour la grille existante
                    this.grille = nouvelleGrille;
                    this.stats = new StatistiquesJeuDeLaVie(grille);
                    torique.setSelected(grille.estTorrique());
                    torique.setText("Grille Torique: " + (grille.estTorrique() ? "Oui" : "Non"));
                    actualiserGrille();
                    actualiserStatistiques();
                }
                actualiserControles();
                JOptionPane.showMessageDialog(this, "Configuration chargée avec succès!",
                        "Chargement", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement du fichier.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Bouton pour le mode éducatif
        modeEducatif = new JButton("Mode Éducatif");
        modeEducatif.addActionListener(e -> {
            FenetreEducative fenetreEducative = new FenetreEducative(this);
            fenetreEducative.setVisible(true);
        });

        changerCouleurCelluleVivante = new JButton("Couleur cellule vivante");
        changerCouleurCelluleMorte = new JButton("Couleur cellule morte");

        changerCouleurCelluleVivante.addActionListener(e -> {
            Color couleur = JColorChooser.showDialog(null, "Choisir une couleur", Color.WHITE);
            if (couleur != null) {
                for (int i = 0; i < HAUTEUR; i++) {
                    for (int j = 0; j < LARGEUR; j++) {
                        boutons[i][j].setCouleurCelluleVivante(couleur);
                        actualiserGrille();
                    }
                }
            }
        });

        changerCouleurCelluleMorte.addActionListener(e -> {
            Color couleur = JColorChooser.showDialog(null, "Choisir une couleur", Color.WHITE);
            if (couleur != null) {
                for (int i = 0; i < HAUTEUR; i++) {
                    for (int j = 0; j < LARGEUR; j++) {
                        boutons[i][j].setCouleurCelluleMorte(couleur);
                        actualiserGrille();
                    }
                }
            }
        });

        afficher_grille = new JToggleButton("Grille visible: Non");
        afficher_grille.addActionListener(e -> {
            boolean afficher = afficher_grille.isSelected();
            afficher_grille.setText("Grille visible: " + (afficher ? "Oui" : "Non"));
            for (int i = 0; i < HAUTEUR; i++) {
                for (int j = 0; j < LARGEUR; j++) {
                    boutons[i][j].interrupteur();
                }
            }
        });

        quitter = new JButton("Quitter");
        quitter.addActionListener(e -> dispose());

        pasAvant = new JButton("Pas Avant");
        pasAvant.addActionListener(e -> {
            if (!enCours) {
                prochaineEtape();
                ajouterHistorique();
                actualiserControles();
            }
        });

        pasArriere = new JButton("Pas Arrière");
        pasArriere.addActionListener(e -> {
            if (!enCours && positionHistorique > 0) {
                positionHistorique--;
                restaurerEtat(positionHistorique);
                actualiserControles();
            }
        });
        pasArriere.setEnabled(false);

        // Organisation des contrôles en deux panneaux pour une meilleure lisibilité
        JPanel controlesPrincipaux = new JPanel();
        controlesPrincipaux.add(boutonConfig);
        controlesPrincipaux.add(torique);
        controlesPrincipaux.add(demarrer);
        controlesPrincipaux.add(arreter);
        controlesPrincipaux.add(pasAvant);
        controlesPrincipaux.add(pasArriere);
        controlesPrincipaux.add(reset);
        controlesPrincipaux.add(agrandirGrille);
        controlesPrincipaux.add(reduireGrille);
        controlesPrincipaux.add(quitter);

        JPanel controlesSecondaires = new JPanel();
        controlesSecondaires.add(sauvegarder);
        controlesSecondaires.add(charger);
        controlesSecondaires.add(modeEducatif);
        controlesSecondaires.add(afficher_grille);
        controlesSecondaires.add(changerCouleurCelluleMorte);
        controlesSecondaires.add(changerCouleurCelluleVivante);

        controles.setLayout(new GridLayout(2, 1));
        controles.add(controlesPrincipaux);
        controles.add(controlesSecondaires);

        // Créer le panneau de statistiques
        JPanel statsPanel = new JPanel(new GridLayout(1, 5));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistiques"));

        labelTailleGrille = new JLabel("", SwingConstants.CENTER);
        labelGeneration = new JLabel("Génération: 0", SwingConstants.CENTER);
        labelVivantes = new JLabel("Cellules vivantes: 0", SwingConstants.CENTER);
        labelNaissances = new JLabel("Naissances: 0", SwingConstants.CENTER);
        labelMorts = new JLabel("Morts: 0", SwingConstants.CENTER);
        labelMoyenne = new JLabel("Moyenne vivantes: 0.00", SwingConstants.CENTER);

        statsPanel.add(labelTailleGrille);
        statsPanel.add(labelGeneration);
        statsPanel.add(labelVivantes);
        statsPanel.add(labelNaissances);
        statsPanel.add(labelMorts);
        statsPanel.add(labelMoyenne);

        // Créer la grille de boutons
        creerGrilleBoutons();

        // Assembler l'interface
        JPanel grillePanel = new JPanel(new GridLayout(HAUTEUR, LARGEUR));
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                grillePanel.add(boutons[i][j]);
            }
        }

        // Encapsuler la grille dans un JScrollPane pour gérer les grandes tailles
        JScrollPane scrollPane = new JScrollPane(grillePanel);
        scrollPane.setPreferredSize(new Dimension(800, 600)); // Taille fixe de la zone de vue
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        panneau.add(controles, BorderLayout.NORTH);
        panneau.add(scrollPane, BorderLayout.CENTER);
        panneau.add(statsPanel, BorderLayout.SOUTH);
        setContentPane(panneau);

        // lance prochaineEtape toutes les <DELAI> ms
        timer = new Timer(DELAI, e -> prochaineEtape());

        // Initialiser l'affichage des statistiques
        actualiserStatistiques();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (timer != null && timer.isRunning()) {
                    timer.stop();
                }
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Agrandit la grille de +1 en hauteur et largeur
     */
    private void agrandirGrilleAction() {
        sauvegarderVersGrilleInfinie();

        // Créer une nouvelle grille plus grande
        int nouvelleHauteur = HAUTEUR + 1;
        int nouvelleLargeur = LARGEUR + 1;

        Grille nouvelleGrille = new Grille(nouvelleHauteur, nouvelleLargeur, grille.estTorrique());

        // Copier les cellules existantes au centre de la nouvelle grille
        int offsetHauteur = 0; // Décalage vers le bas (0 = en haut, 1 = centré)
        int offsetLargeur = 0; // Décalage vers la droite (0 = à gauche, 1 = centré)

        // Pour centrer, utiliser ces valeurs :
        // int offsetHauteur = 1;
        // int offsetLargeur = 1;

        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                int newI = i + offsetHauteur;
                int newJ = j + offsetLargeur;
                if (newI < nouvelleHauteur && newJ < nouvelleLargeur) {
                    nouvelleGrille.getCellule(newI, newJ).setEtat(grille.getCellule(i, j).estVivant());
                }
            }
        }

        // Mettre à jour les dimensions
        this.HAUTEUR = nouvelleHauteur;
        this.LARGEUR = nouvelleLargeur;

        // Remplacer l'ancienne grille
        this.grille = nouvelleGrille;


        restaurerDepuisGrilleInfinie();
        // Réinitialiser l'historique (car les dimensions ont changé)
        historique.clear();
        positionHistorique = -1;
        ajouterHistorique();

        // Recréer complètement l'interface
        recreerInterface(grille);

        // Garder la taille de fenêtre fixe
        setSize(getSize()); // Maintenir la taille actuelle

        // Mettre à jour l'affichage
        actualiserStatistiques();
        actualiserControles();

    }

    /**
     * Réduit la grille de -1 en hauteur et largeur
     */
    private void reduireGrilleAction() {
        sauvegarderVersGrilleInfinie();

        // Vérifier que la grille a une taille minimale (par exemple 5x5)
        if (HAUTEUR < 5 || LARGEUR < 5) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de réduire davantage : taille minimale atteinte",
                    "Réduction impossible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Créer une nouvelle grille plus petite
        int nouvelleHauteur = HAUTEUR - 1;
        int nouvelleLargeur = LARGEUR - 1;

        Grille nouvelleGrille = new Grille(nouvelleHauteur, nouvelleLargeur, grille.estTorrique());

        for (int i = 0; i < nouvelleHauteur; i++) {
            for (int j = 0; j < nouvelleLargeur; j++) {
                nouvelleGrille.getCellule(i, j).setEtat(grille.getCellule(i, j).estVivant());
            }
        }

        // Mettre à jour les dimensions
        this.HAUTEUR = nouvelleHauteur;
        this.LARGEUR = nouvelleLargeur;

        // Remplacer l'ancienne grille
        this.grille = nouvelleGrille;

        // Réinitialiser l'historique (car les dimensions ont changé)
        restaurerDepuisGrilleInfinie();
        historique.clear();
        positionHistorique = -1;
        ajouterHistorique();

        // Recréer complètement l'interface
        recreerInterface(grille);

        // Garder la taille de fenêtre fixe
        setSize(getSize());

        // Mettre à jour l'affichage
        actualiserStatistiques();
        actualiserControles();
    }

    public void setTypes(Types nouveau_type) {
        this.TYPE = nouveau_type;
        this.grille = Configuration.gAlea(LARGEUR, HAUTEUR, 0.3);
        if (nouveau_type == Types.ALEA) {
            this.grille = Configuration.gAlea(LARGEUR, HAUTEUR, 0.3);
        } else if (nouveau_type == Types.CANNON) {
            this.grille = Configuration.gCannon(HAUTEUR, LARGEUR);
        } else if (nouveau_type == Types.PLANNEUR) {
            this.grille = Configuration.gPlanneur(HAUTEUR, LARGEUR);
        }
        initialiserGrilleInfinie();
    }

    public JeuDeLaVieGUI() {
        this(20, 30, 200, Types.PLANNEUR);
    }

    /**
     * Crée la grille de boutons
     */
    private void creerGrilleBoutons() {
        boutons = new CelluleBouton[HAUTEUR][LARGEUR];
        boolean doitCacherBordureInitiale = !afficher_grille.isSelected();

        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                CelluleBouton b = new CelluleBouton(i, j);
                b.setVivant(grille.getCellule(i, j).estVivant());

                final int ligne = i;
                final int col = j;
                b.addActionListener(e -> {
                    if (!enCours) {
                        b.inverserEtat();
                        grille.getCellule(ligne, col).inverserEtat();
                        // Mettre à jour les statistiques après modification manuelle
                        stats = new StatistiquesJeuDeLaVie(grille); // Recalculer entièrement
                        actualiserStatistiques();
                    }
                });

                if (!doitCacherBordureInitiale) {
                    b.interrupteur();
                }

                boutons[i][j] = b;
            }
        }
    }

    /**
     * Recrée l'interface avec une nouvelle grille (utilisé lors du chargement)
     */
    private void recreerInterface(Grille nouvelleGrille) {
        this.grille = nouvelleGrille;

        // Recréer la grille de boutons
        creerGrilleBoutons();

        // Recréer le panneau de la grille
        JPanel grillePanel = new JPanel(new GridLayout(HAUTEUR, LARGEUR));
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                grillePanel.add(boutons[i][j]);
            }
        }

        // Remplacer le panneau central avec scrollpane
        Container contentPane = getContentPane();
        Component[] components = contentPane.getComponents();
        for (Component component : components) {
            if (component instanceof JScrollPane) {
                contentPane.remove(component);
                JScrollPane scrollPane = new JScrollPane(grillePanel);
                scrollPane.setPreferredSize(new Dimension(800, 600));
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                contentPane.add(scrollPane, BorderLayout.CENTER);
                break;
            }
        }

        // Rafraîchir l'affichage
        revalidate();
        repaint();
    }

    /**
     * calcul la prochaine etape de la simulation puis l'update
     */
    private void prochaineEtape() {
        sauvegarderVersGrilleInfinie();
        ajouterHistorique(); // Sauvegarder l'état actuel avant de le modifier
        grille.jeu(); // update la grille ( a rename ? nom de methode peu explicite )
        grille.actualise();
        stats.mettreAJourStatistiques(); // Mettre à jour les statistiques
        actualiserGrille();
        actualiserStatistiques(); // Mettre à jour l'affichage des statistiques
        actualiserControles(); // Mettre à jour les boutons (ex: Pas Arrière activé)
    }

    /**
     * update l'affichage de la grille
     */
    public void actualiserGrille() {
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                boutons[i][j].setVivant(grille.getCellule(i, j).estVivant());
            }
        }
    }

    /**
     * Met à jour l'affichage des statistiques
     */
    private void actualiserStatistiques() {
        labelTailleGrille.setText("Grille: " + HAUTEUR + "×" + LARGEUR);
        labelGeneration.setText("Génération: " + stats.getGenerationCourante());
        labelVivantes.setText("Cellules vivantes: " + stats.getNombreCellulesVivantes());
        labelNaissances.setText("Naissances: " + stats.getNaissances());
        labelMorts.setText("Morts: " + stats.getMorts());
        labelMoyenne.setText(String.format("Moyenne vivantes: %.1f", stats.getMoyenneVivantes()) + "%");
    }

    /**
     * active ou noms les boutons si on run la simulation
     */
    private void actualiserControles() {
        demarrer.setEnabled(!enCours);
        arreter.setEnabled(enCours);
        torique.setEnabled(!enCours);
        pasAvant.setEnabled(!enCours);
        pasArriere.setEnabled(!enCours && positionHistorique > 0);
        // Désactiver la sauvegarde et le chargement pendant la simulation
        sauvegarder.setEnabled(!enCours);
        charger.setEnabled(!enCours);
        boutonConfig.setEnabled(!enCours);
        agrandirGrille.setEnabled(!enCours);
        reduireGrille.setEnabled(!enCours && HAUTEUR > 5 && LARGEUR > 5);

        // Le mode éducatif reste toujours accessible
    }

    /**
     * Ajoute l'état actuel à l'historique
     */
    private void ajouterHistorique() {
        // Créer une copie de la grille actuelle
        Grille copie = copierGrille(grille);

        // Si on a modifié après avoir utilisé le pas arrière, supprimer l'historique suivant
        while (historique.size() > positionHistorique + 1) {
            historique.remove(historique.size() - 1);
        }

        historique.add(copie);
        positionHistorique = historique.size() - 1;
    }

    /**
     * Crée une copie profonde de la grille
     */
    private Grille copierGrille(Grille source) {
        Grille copie = new Grille(source.getHauteur(), source.getLargeur(), source.estTorrique());

        for (int i = 0; i < source.getHauteur(); i++) {
            for (int j = 0; j < source.getLargeur(); j++) {
                copie.getCellule(i, j).setEtat(source.getCellule(i, j).estVivant());
            }
        }

        return copie;
    }

    /**
     * Restaure un état précédent à partir de l'historique
     */
    private void restaurerEtat(int index) {
        if (index >= 0 && index < historique.size()) {
            Grille etatPrecedent = historique.get(index);

            // Copier l'état précédent dans la grille actuelle
            for (int i = 0; i < grille.getHauteur(); i++) {
                for (int j = 0; j < grille.getLargeur(); j++) {
                    grille.getCellule(i, j).setEtat(etatPrecedent.getCellule(i, j).estVivant());
                }
            }

            actualiserGrille();
        }
    }

    /**
     * Applique de nouveaux paramètres à la simulation
     * À ajouter dans la classe JeuDeLaVieGUI
     */
    public void appliquerNouveauxParametres(int nouvelleHauteur, int nouvelleLargeur, int nouveauDelai, Types nouveauType) {
        // Arrêter la simulation si elle est en cours
        if (enCours) {
            timer.stop();
            enCours = false;
        }

        // Vérifier si les dimensions ont changé
        boolean dimensionsChangees = (nouvelleHauteur != this.HAUTEUR || nouvelleLargeur != this.LARGEUR);

        // Mettre à jour les paramètres
        this.HAUTEUR = nouvelleHauteur;
        this.LARGEUR = nouvelleLargeur;
        this.DELAI = nouveauDelai;
        this.TYPE = nouveauType;

        // Mettre à jour le timer avec le nouveau délai
        if (timer != null) {
            timer.setDelay(nouveauDelai);
        }

        // Créer une nouvelle grille selon le type
        if (nouveauType == Types.ALEA) {
            this.grille = Configuration.gAlea(LARGEUR, HAUTEUR, 0.3);
        } else if (nouveauType == Types.CANNON) {
            this.grille = Configuration.gCannon(HAUTEUR, LARGEUR);
        } else if (nouveauType == Types.PLANNEUR) {
            this.grille = Configuration.gPlanneur(HAUTEUR, LARGEUR);
        }

        // Réinitialiser les statistiques
        this.stats = new StatistiquesJeuDeLaVie(grille);
        initialiserGrilleInfinie();
        // Appliquer l'état torique actuel
        grille.setEstTorrique(torique.isSelected());

        // Réinitialiser l'historique
        historique.clear();
        positionHistorique = -1;
        ajouterHistorique();

        // Si les dimensions ont changé, recréer complètement l'interface
        if (dimensionsChangees) {
            recreerInterface(grille);
            // Ajuster la taille de la fenêtre à la nouvelle grille
            pack(); // Redimensionne automatiquement la fenêtre selon son contenu
            setLocationRelativeTo(null); // Recentre la fenêtre
        } else {
            // Sinon, juste mettre à jour l'affichage
            actualiserGrille();
        }

        // Mettre à jour les statistiques et contrôles
        actualiserStatistiques();
        actualiserControles();

        // Message de confirmation
        JOptionPane.showMessageDialog(this,
                String.format("Configuration appliquée :\nGrille: %d×%d cellules\nDélai: %d ms\nType: %s",
                        LARGEUR, HAUTEUR, DELAI, nouveauType.toString()),
                "Configuration", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Génère une clé unique pour une position dans la grille infinie
     */
    private String genererCle(int x, int y) {
        return x + "," + y;
    }

    private void sauvegarderVersGrilleInfinie() {
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                int xAbsolu = offsetX + j;
                int yAbsolu = offsetY + i;
                String cle = genererCle(xAbsolu, yAbsolu);

                if (grille.getCellule(i, j).estVivant()) {
                    cellulesInfinies.put(cle, true);
                } else {
                    cellulesInfinies.remove(cle);
                }
            }
        }
    }

    private void initialiserGrilleInfinie() {
        cellulesInfinies.clear();
        offsetX = 0;
        offsetY = 0;
        sauvegarderVersGrilleInfinie();
    }

    private void restaurerDepuisGrilleInfinie() {
        for (int i = 0; i < HAUTEUR; i++) {
            for (int j = 0; j < LARGEUR; j++) {
                int xAbsolu = offsetX + j;
                int yAbsolu = offsetY + i;
                String cle = genererCle(xAbsolu, yAbsolu);

                boolean vivant = cellulesInfinies.containsKey(cle);
                grille.getCellule(i, j).setEtat(vivant);
            }
        }
    }

    /**
     * classe principale (lance le gui)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JeuDeLaVieGUI(30, 30, 250, Types.PLANNEUR));
        //SwingUtilities.invokeLater(() -> new JeuDeLaVieGUI());
    }
}