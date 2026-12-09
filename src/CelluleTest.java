package src;
import org.junit.*;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class CelluleTest {

    private List<Cellule> voisins; //les voisins du cellule
    private Cellule cellule;//la cellule en question
    Cellule voisinHaut;
    Cellule voisinBas;
    Cellule voisinDroit;
    Cellule voisinGauche;
    Cellule voisinHautDroit;
    Cellule voisinBasDroit;
    Cellule voisinHautGauche;
    Cellule voisinBasGauche;

    @Before
    public void setUp() {
        //les voisins de la cellule
        voisinHaut = new Cellule();
        voisinBas = new Cellule();
        voisinDroit = new Cellule();
        voisinGauche = new Cellule();
        voisinHautDroit = new Cellule();
        voisinBasDroit = new Cellule();
        voisinHautGauche = new Cellule();
        voisinBasGauche = new Cellule();

        cellule = new Cellule();
        voisins = new ArrayList<>();

        voisins.add(voisinHaut);
        voisins.add(voisinBas);
        voisins.add(voisinDroit);
        voisins.add(voisinGauche);
        voisins.add(voisinHautDroit);
        voisins.add(voisinBasDroit);
        voisins.add(voisinHautGauche);
        voisins.add(voisinBasGauche);
    }

    @Test
    public void estVivantTest() {
        assertEquals("la cellule doit être morte au debut", false, cellule.estVivant());
    }

    @Test
    public void getEtatFuturTest() {
        assertEquals("la cellule est normalement morte dans le future", false, cellule.getEtatFutur());
    }


    @Test
    public void setEtatTest() {
        cellule.setEtat(true);
        assertEquals("la cellule doit être vivante", true, cellule.estVivant());
    }

    @Test
    public void getVoisinsTest() {
        assertEquals("nombre de voisins doit être 0 au debut", null, cellule.getVoisins());
        
    }

    @Test
    public void setVoisinsTest() {
        cellule.setVoisins(voisins);
        assertEquals("nombre de voisins doit être 8", 8, cellule.getVoisins().size());
        
    }

    @Test
    public void naitTest() {
        cellule.nait();
        assertEquals("la cellule naitra : elle devrai être vivante", true, cellule.getEtatFutur());
    }

    @Test
    public void meurtTest() {
        cellule.meurt();
        assertEquals("la cellule mourra : elle devrai être morte", false, cellule.getEtatFutur());
    }


    @Test
    public void inverserEtatTest() {
        cellule.setEtat(true);
        cellule.inverserEtat();
        assertEquals("l'état doit être false car inverser", false, cellule.estVivant());
        
    }

    @Test
    public void calculeEtatFuturTest1() {
        cellule.setVoisins(voisins);
        cellule.setEtat(true);
        cellule.calculeEtatFutur();
        assertEquals("Mort par solitude : echoué", false, cellule.getEtatFutur());
    }

    @Test
    public void calculeEtatFuturTest2() {
        cellule.setVoisins(voisins);
        cellule.setEtat(true);
        voisinHaut.setEtat(true);
        voisinBas.setEtat(true);
        voisinGauche.setEtat(true);
        voisinDroit.setEtat(true);
        cellule.calculeEtatFutur();
        assertEquals("Mort par surpopulation : echoué", false, cellule.getEtatFutur());
        
    }

    @Test
    public void calculeEtatFuturTest3() {
        cellule.setVoisins(voisins);
        cellule.setEtat(false);
        voisinHaut.setEtat(false);
        cellule.calculeEtatFutur();
        assertEquals("Naissance : echoué", false, cellule.getEtatFutur());
        
    }

    @Test
    public void calculeEtatFuturTest4_1() {
        cellule.setVoisins(voisins);
        cellule.setEtat(true);
        cellule.calculeEtatFutur();
        assertEquals("Survie : echoué (3 voinsins vivants)", false, cellule.getEtatFutur());
        
    }
    
    @Test
    public void calculeEtatFuturTest4_2() {
        cellule.setVoisins(voisins);
        cellule.setEtat(true);
        voisinDroit.setEtat(false);
        cellule.calculeEtatFutur();
        assertEquals("Survie : echoué (2 voinsins vivants)", false, cellule.getEtatFutur());
        
    }
}

