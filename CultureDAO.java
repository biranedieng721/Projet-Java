package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CultureDAO {

    // Enregistre une Cereale, Legume ou Verger dans la table "cultures"
    public void enregistrer(Culture culture, int parcId) {
        String sql = "INSERT INTO cultures (parc_id, nom, surface, rendement_hectare, type, "
                   + "recolte_manuelle, nombre_arbres, rendement_par_arbre) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, parcId);
            stmt.setString(2, culture.nom);
            stmt.setDouble(3, culture.surface);
            stmt.setDouble(4, culture.rendementHectare);

            if (culture instanceof Legume legume) {
                stmt.setString(5, "LEGUME");
                stmt.setBoolean(6, legume.recolteManuelle());
                stmt.setNull(7, java.sql.Types.INTEGER);
                stmt.setNull(8, java.sql.Types.DOUBLE);
            } else if (culture instanceof Verger verger) {
                stmt.setString(5, "VERGER");
                stmt.setNull(6, java.sql.Types.BOOLEAN);
                stmt.setInt(7, verger.getNombreArbres());
                stmt.setDouble(8, verger.getRendementParArbre());
            } else { // Cereale
                stmt.setString(5, "CEREALE");
                stmt.setNull(6, java.sql.Types.BOOLEAN);
                stmt.setNull(7, java.sql.Types.INTEGER);
                stmt.setNull(8, java.sql.Types.DOUBLE);
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Récupère toutes les cultures d'un parc depuis la base
    public List<Culture> listerParParc(int parcId) {
        List<Culture> resultat = new ArrayList<>();
        String sql = "SELECT * FROM cultures WHERE parc_id = ?";

        try (Connection conn = ConnexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, parcId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String type = rs.getString("type");
                String nom = rs.getString("nom");
                double surface = rs.getDouble("surface");
                double rendementHectare = rs.getDouble("rendement_hectare");

                Culture c;
                switch (type) {
                    case "LEGUME":
                        boolean recolteManuelle = rs.getBoolean("recolte_manuelle");
                        c = new Legume(nom, surface, rendementHectare, recolteManuelle);
                        break;
                    case "VERGER":
                        int nombreArbres = rs.getInt("nombre_arbres");
                        double rendementParArbre = rs.getDouble("rendement_par_arbre");
                        c = new Verger(nom, surface, rendementParArbre, nombreArbres);
                        break;
                    default: // CEREALE
                        c = new Cereale(nom, surface, rendementHectare);
                }
                resultat.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultat;
    }
}
