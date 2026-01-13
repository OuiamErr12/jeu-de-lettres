package model;

import java.text.Normalizer;

/**
 * 
 * @author ProjetJava12 (Lï¿½on Servais)
 * @return
 */
public class Mot {

	private String valeur;
	private String categorie;
	private int longueur;

	public int getLongueur() {
		return longueur;
	}

	public void setLongueur(int longueur) {
		this.longueur = longueur;
	}

	/**
	 * Paramï¿½tre dï¿½faut du mot
	 * 
	 * @param valeur
	 * @param categorie
	 */
	public Mot(String valeur, String categorie) {
		this.valeur = format(valeur);
		this.categorie = categorie;
		this.longueur = this.valeur.length();
	}

	public Mot(String valeur) {
		this(valeur, "Général"); // Default category
	}

	public String getCategorie() {
		return categorie;
	}

	public void setCategorie(String categorie) {
		this.categorie = categorie;
	}

	/**
	 * Attribue un mot ï¿½ valeur
	 * 
	 * @param valeur
	 */
	public void setValeur(String valeur) {
		this.valeur = valeur;
	}

	/**
	 * 
	 * @return la valeur
	 */
	public String getValeur() {
		return valeur;
	}

	public static String format(String valeur) {
		String mot = Normalizer.normalize(valeur, Normalizer.Form.NFD);
		return mot.replaceAll("[^\\p{ASCII}]", "").toUpperCase();
	}
}
