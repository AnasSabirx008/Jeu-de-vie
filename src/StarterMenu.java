
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.JDialog;


/**
 * Classe représentant le menu de démarrage du jeu de la vie. Permet de
 * configurer les paramètres de jeu avant de lancer la simulation.
 */
public class StarterMenu extends JDialog {

    // Composants de l'interface
    private JButton play;          // Bouton pour lancer le jeu
    private JButton quit;         // Bouton pour quitter l'application
    private JTextField hauteur;    // Champ pour saisir la hauteur de la grille
    private JTextField largeur;    // Champ pour saisir la largeur de la grille
    private JSlider refreshrate;   // Slider pour choisir la vitesse de rafraîchissement
    private JToggleButton fullscreen; // Bouton pour activer/désactiver le mode plein écran
    private JToggleButton alea; // Bouton pour activer/désactiver le mode plein écran
    private JToggleButton planneur; // Bouton pour activer/désactiver le mode plein écran
    private JToggleButton cannon; // Bouton pour activer/désactiver le mode plein écran
    private ButtonGroup grouptype = new ButtonGroup();

    /**
     * Constructeur de la classe StarterMenu. Initialise et configure
     * l'interface graphique du menu.
     */
    public StarterMenu(JeuDeLaVieGUI parent) {
        super(parent, "Configuration", true); // true = modal

        setSize(300, 200);
        setLayout(new FlowLayout());

        // Récupération de l'appareil graphique par défaut
        GraphicsDevice device = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();

        // Création des panneaux principaux
        JPanel menu = new JPanel(new BorderLayout());            // Panneau principal
        JPanel Panelrefreshrate = new JPanel(new BorderLayout());            // Panneau principal
        JPanel hauteurlargeurmenu = new JPanel(new FlowLayout()); // Panneau pour les dimensions
        JPanel playquitmenu = new JPanel(new FlowLayout());      // Panneau pour les boutons jouer/quitter
        JPanel gametype = new JPanel(new BorderLayout());      // Panneau pour les boutons jouer/quitter

        // Configuration du bouton Jouer
        play = new JButton("Appliquer");
        play.addActionListener(e -> {

            // Récupération de tous les paramètres
            int nouvelleHauteur = this.gethauteur();
            int nouvelleLargeur = this.getlargeur();
            int nouveauDelai = this.getrefreshrate();
            Types nouveauType = this.gettype();

            // Application des nouveaux paramètres
            parent.appliquerNouveauxParametres(nouvelleHauteur, nouvelleLargeur, nouveauDelai, nouveauType);

            // Activation du mode plein écran si sélectionné
            if (fullscreen.isSelected())  {
                parent.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
            else if (alea.isSelected()){
                parent.setTypes(Types.ALEA);
                parent.actualiserGrille();
            } 
            else if (cannon.isSelected()){
                parent.setTypes(Types.CANNON);
                parent.actualiserGrille();
            } 

            else if (planneur.isSelected()){
                parent.setTypes(Types.PLANNEUR);
                parent.actualiserGrille();
            } 
            // Fermeture du menu
            dispose();
        });

        // Configuration du bouton Plein écran
        fullscreen = new JToggleButton("Plein ecran");
        alea = new JToggleButton("Alea");
        cannon = new JToggleButton("Cannon");
        planneur = new JToggleButton("Planneur");
        grouptype.add(alea);
        grouptype.add(planneur);
        grouptype.add(cannon);

        // Configuration du bouton Quitter
        quit = new JButton("Quitter");
        quit.addActionListener(e -> dispose()); // Ferme la fenêtre lorsqu'on clique

        // Configuration du champ Hauteur
        hauteur = new JTextField("entre 1 et 80", 10);
        hauteur.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Efface tout le texte
                hauteur.setText("");
            }
        });

        // Configuration du champ Largeur
        largeur = new JTextField("entre 1 et 120", 10);
        largeur.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Efface tout le texte
                largeur.setText("");
            }
        });

        // Configuration du slider pour la vitesse de rafraîchissement
        refreshrate = new JSlider(50, 950, 200); // Min: 50, Max: 950, Valeur initiale: 200
        refreshrate.setMajorTickSpacing(200);     // Grandes graduations tous les 200
        refreshrate.setMinorTickSpacing(100);     // Petites graduations tous les 100
        refreshrate.setPaintTicks(true);          // Affiche les graduations
        refreshrate.setPaintLabels(true);         // Affiche les valeurs
        Panelrefreshrate.add(refreshrate, BorderLayout.SOUTH);
        Panelrefreshrate.add(new JLabel("Temps de rafraîchissement (ms) :", SwingConstants.CENTER), BorderLayout.CENTER);

        // Ajout des composants aux panneaux
        hauteurlargeurmenu.add(new JLabel("Hauteur:"));
        hauteurlargeurmenu.add(hauteur);
        hauteurlargeurmenu.add(new JLabel("Largeur:"));
        hauteurlargeurmenu.add(largeur);
        hauteurlargeurmenu.add(fullscreen);

        gametype.add(alea, BorderLayout.NORTH);
        gametype.add(cannon, BorderLayout.CENTER);
        gametype.add(planneur, BorderLayout.SOUTH);

        playquitmenu.add(quit);
        playquitmenu.add(play);

        // Organisation des panneaux dans le panneau principal
        menu.add(playquitmenu, BorderLayout.NORTH);
        menu.add(Panelrefreshrate, BorderLayout.CENTER);
        menu.add(gametype, BorderLayout.EAST);
        menu.add(hauteurlargeurmenu, BorderLayout.SOUTH);

        // Configuration de la fenêtre
        setContentPane(menu);
        //setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Ferme l'application quand on quitte
        pack(); // Ajuste la taille de la fenêtre
        setLocationRelativeTo(null); // Centre la fenêtre
        //setLocationRelativeTo(parent);
        setVisible(true); // Rend la fenêtre visible
    }

    /**
     * Récupère la hauteur de la grille saisie par l'utilisateur.
     *
     * @return La hauteur de la grille (20 par défaut si saisie invalide)
     */
    public int gethauteur() {
        // En mode plein écran, calcule le nombre maximal de cellules qui peuvent tenir à l'écran
        if (fullscreen.isSelected()) {
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            // Taille fixe d'une cellule (bouton) + espace pour les contrôles
            int tailleCellule = 20; // Taille approximative d'un bouton CelluleBouton
            int espaceControles = 150; // Espace pour les panneaux de contrôle et stats
            int hauteurMaxCellules = ((int) screenSize.getHeight() - espaceControles) / tailleCellule;
            return Math.min(80, Math.max(10, hauteurMaxCellules)); // Entre 10 et 80 cellules
        }

        // Tentative de conversion de la saisie en entier
        int return_value;
        try {
            return_value = Integer.parseInt(this.hauteur.getText());
            // Limites pour éviter une grille trop grande ou trop petite
            if (return_value > 0 && return_value <= 80) {
                if (cannon.isSelected() && return_value < 10) {
                    JOptionPane.showMessageDialog(this,
                            "Le pattern Cannon nécessite une hauteur d'au moins 10 cellules, valeur 30 prise par défaut");
                    return 30;
                }
                else if (planneur.isSelected() && return_value < 4) {
                    JOptionPane.showMessageDialog(this,
                            "Le pattern Planneur nécessite une hauteur d'au moins 4 cellules, valeur 30 prise par défaut");
                    return 30;
                }
                return return_value;
            } else {
                throw new NumberFormatException("Valeur hors limites");
            }
        } catch (NumberFormatException e) {
            // Message d'erreur si la saisie n'est pas un nombre
            if (cannon.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Hauteur doit être un entier entre 10 et 80 cellules pour Cannon, valeur 30 prise par défaut");
                return 30;
            }
            if (planneur.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Hauteur doit être un entier entre 4 et 80 cellules pour Planneur, valeur 30 prise par défaut");
                return 30;
            }
            else {
                JOptionPane.showMessageDialog(this,
                        "Hauteur doit être un entier entre 1 et 80 cellules, valeur 20 prise par défaut");
            }
        }
        return 20; // Valeur par défaut
    }

    /**
     * Récupère la largeur de la grille saisie par l'utilisateur.
     *
     * @return La largeur de la grille (30 par défaut si saisie invalide)
     */
    public int getlargeur() {
        // En mode plein écran, calcule le nombre maximal de cellules qui peuvent tenir à l'écran
        if (fullscreen.isSelected()) {
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            // Taille fixe d'une cellule (bouton)
            int tailleCellule = 20; // Taille approximative d'un bouton CelluleBouton
            int espaceMarges = 50; // Marges de la fenêtre
            int largeurMaxCellules = ((int) screenSize.getWidth() - espaceMarges) / tailleCellule;
            return Math.min(120, Math.max(15, largeurMaxCellules)); // Entre 15 et 120 cellules
        }

        // Tentative de conversion de la saisie en entier
        int retval;
        try {
            retval = Integer.parseInt(this.largeur.getText());
            // Limites pour éviter une grille trop grande ou trop petite
            if (retval > 0 && retval <= 120) {
                if (cannon.isSelected() && retval < 37) {
                    JOptionPane.showMessageDialog(this,
                            "Le pattern Cannon nécessite une largeur d'au moins 37 cellules, valeur 37 prise par défaut");
                    return 37;
                }
                else if (planneur.isSelected() && retval < 6) {
                    JOptionPane.showMessageDialog(this,
                            "Le pattern Planneur nécessite une largeur d'au moins 6 cellules, valeur 30 prise par défaut");
                    return 30;
                }
                return retval;
            } else {
                throw new NumberFormatException("Valeur hors limites");
            }
        } catch (NumberFormatException e) {
            // Message d'erreur si la saisie n'est pas un nombre
            if (cannon.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Largeur doit être un entier entre 37 et 120 cellules pour Cannon, valeur 37 prise par défaut");
                return 37;
            }
            else if (planneur.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Largeur doit être un entier entre 6 et 120 cellules pour Planneur, valeur 30 prise par défaut");
                return 30;
            }
            else {
                JOptionPane.showMessageDialog(this,
                        "Largeur doit être un entier entre 1 et 120 cellules, valeur 30 prise par défaut");
            }
        }
        return 30; // Valeur par défaut
    }

    /**
     * Récupère la vitesse de rafraîchissement choisie via le slider.
     *
     * @return La valeur actuelle du slider
     */
    public int getrefreshrate() {
        return refreshrate.getValue();
    }

    public Types gettype() {
        if (alea.isSelected()) {
            return Types.ALEA;
        } else if (cannon.isSelected()) {
            return Types.CANNON;
        } else if (planneur.isSelected()) {
            return Types.PLANNEUR;
        }
        return Types.ALEA; // Par défaut
    }
}
