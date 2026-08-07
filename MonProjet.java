package com.example;

import java.util.ArrayList;
import java.util.List;

abstract class Culture {
    protected String nom;
    protected double surface;
    protected double rendementHectare;

    public Culture(String nom, double surface, double rendementHectare) {
        this.nom = nom;
        this.surface = surface;
        this.rendementHectare = rendementHectare;
    }

    public abstract double calculerProduction();

    public void afficher() {
        System.out.println("nom:" + nom + "|surface:" + surface + "|calculerProduction:" + calculerProduction());
    }
}

class Cereale extends Culture {
    public Cereale(String nom, double surface, double rendementHectare) {
        super(nom, surface, rendementHectare);
    }

    @Override
    public double calculerProduction() {
        return surface * rendementHectare;
    }
}

class Legume extends Culture implements Irrigable {
    private boolean recolteManuelle;

    public Legume(String nom, double surface, double rendementHectare, boolean recolteManuelle) {
        super(nom, surface, rendementHectare);
        this.recolteManuelle = recolteManuelle;
    }

    public boolean recolteManuelle() {
        return recolteManuelle;
    }

    @Override
    public double calculerProduction() {
        double production = surface * rendementHectare;
        if (recolteManuelle) {
            production *= 0.9;
        }
        return production;
    }

    @Override
    public double besoinEau() {
        return 200;
    }
}

class Verger extends Culture implements Irrigable {
    private int nombreArbres;
    private double rendementParArbre;

    public Verger(String nom, double surface, double rendementParArbre, int nombreArbres) {
        super(nom, surface, 0);
        this.rendementParArbre = rendementParArbre;
        this.nombreArbres = nombreArbres;
    }

    public int getNombreArbres() {
        return nombreArbres;
    }

    public double getRendementParArbre() {
        return rendementParArbre;
    }

    @Override
    public double calculerProduction() {
        return nombreArbres * rendementParArbre;
    }

    @Override
    public double besoinEau() {
        return 300;
    }
}

interface Irrigable {
    double besoinEau();
}

class Parc {
    private List<Culture> cultures = new ArrayList<>();

    public void ajouter(Culture c) {
        cultures.add(c);
    }

    public double productionTotale() {
        double total = 0;
        for (Culture c : cultures)
            total += c.calculerProduction();
        return total;
    }

    public double besoinEauTotal() {
        double total = 0;
        for (Culture c : cultures) {
            if (c instanceof Irrigable) {
                Irrigable irrigable = (Irrigable) c;
                total += irrigable.besoinEau() * c.surface;
            }
        }
        return total;
    }

    public void afficherBilan() {
        for (Culture c : cultures) {
            c.afficher();
        }
        System.out.println("Production totale:" + productionTotale());
        System.out.println("Besoin en eau total:" + besoinEauTotal());
    }
}

public class MonProjet {
    public static void main(String[] args) {
        Parc parc = new Parc();
        Cereale ble = new Cereale("Ble", 11, 9.5);
        Legume tomate = new Legume("Tomate", 4, 28, true);
        Legume carotte = new Legume("Carotte", 4, 21, false);
        Verger cocotier = new Verger("cocotier", 6, 0.25, 300);

        parc.ajouter(ble);
        parc.ajouter(tomate);
        parc.ajouter(carotte);
        parc.ajouter(cocotier);

        // Affichage du bilan (comme avant)
        parc.afficherBilan();

        // Sauvegarde de chaque culture dans la base MySQL (parc id = 1, voir schema.sql)
        CultureDAO dao = new CultureDAO();
        int parcId = 1;
        dao.enregistrer(ble, parcId);
        dao.enregistrer(tomate, parcId);
        dao.enregistrer(carotte, parcId);
        dao.enregistrer(cocotier, parcId);
        System.out.println("Cultures enregistrées dans la base de données.");

        // Relecture depuis la base pour vérifier que la persistance fonctionne
        System.out.println("\n--- Relecture depuis MySQL ---");
        List<Culture> culturesDepuisBD = dao.listerParParc(parcId);
        for (Culture c : culturesDepuisBD) {
            c.afficher();
        }
    }
}
