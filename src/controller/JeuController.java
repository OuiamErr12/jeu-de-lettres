package controller;

import java.io.IOException;
import model.Jeu;
import model.Mot;
import model.Joueur;
import java.io.PrintWriter;
import vue.JeuVue;

public class JeuController {
	Jeu model;
	JeuVue view;

	public JeuController(Jeu model) {
		this.model = model;
	}

	public boolean traiterProposition(Mot mot) {
		try {
			// Le modele renvoie maintenant un boolean pour dire si c'est bon
			return model.TraitementProposition(mot);
		} catch (IOException e) {
			// Propagate or handle error
			e.printStackTrace();
			return false;
		}
	}

	public void updateMotActuel() {
		model.updateActuel();
	}

	public void exportStats(String filepath) {
		try (PrintWriter writer = new PrintWriter(filepath, "UTF-8")) {
			Joueur j1 = model.getJoueur1();
			Joueur j2 = model.getJoueur2();

			writer.println("Statistiques des joueurs");
			writer.println("========================");
			writer.println("Joueur 1 (" + j1.getPseudo() + "):");
			writer.println("  Score: " + j1.getScore());
			writer.println("  Parties jouées: " + j1.getPartiesJouees());
			writer.println("  Parties gagnées: " + j1.getPartiesGagnees());

			if (model.isModeMulti() && j2 != null) {
				writer.println();
				writer.println("Joueur 2 (" + j2.getPseudo() + "):");
				writer.println("  Score: " + j2.getScore());
				writer.println("  Parties jouées: " + j2.getPartiesJouees());
				writer.println("  Parties gagnées: " + j2.getPartiesGagnees());
			}
			writer.println();
			writer.println("Date: " + new java.util.Date());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private boolean testerSaisie(String s) {
		if (s.length() != 5)
			return false;
		for (char c : s.toCharArray()) {
			if (!Character.isLetter(c))
				return false;
		}
		return true;
	}

	public boolean setProposition(String s) {
		if (!testerSaisie(s)) {
			if (view != null)
				view.affiche("Entrez un mot de 5 lettres");
			return false;
		}
		model.setProposition(s);
		return true;
	}

	public void addView(JeuVue view) {
		this.view = view;
	}

	@Override
	public String toString() {
		return model.toString();
	}
}
