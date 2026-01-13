package model;

import java.io.*;
import java.util.*;
import model.Validator.*;

public class Jeu extends Observable {

	private Joueur joueur1 = new Joueur();
	private Joueur joueur2;
	private Joueur joueurCourant = joueur1;
	private boolean modeMulti = false;
	private Mot motCorrect;
	private String motActuel;
	private String proposition;
	private char[] lettresActuelles;
	private boolean motTrouve = false;
	private IWordValidator validator;

	// Category management
	private Map<String, List<String>> motsParCategorie = new HashMap<>();
	private List<String> categories = new ArrayList<>();
	private String categorieSelectionnee = "Toutes";

	// Liste de mots deja joues pour ne plus proposer les memes aux joueurs
	private ArrayList<String> motDejaChoisis = new ArrayList<String>();

	public Jeu() {
		chargerMots();
		// Default to local validator, can be changed
		this.validator = new LocalValidator();
	}

	public void setValidator(IWordValidator validator) {
		this.validator = validator;
	}

	private void chargerMots() {
		try (BufferedReader br = new BufferedReader(new FileReader("liste-mot.txt"))) {
			String ligne;
			while ((ligne = br.readLine()) != null) {
				String[] parts = ligne.split(";");
				if (parts.length >= 2) {
					String mot = parts[0];
					String cat = parts[1];

					motsParCategorie.computeIfAbsent(cat, k -> new ArrayList<>()).add(ligne);
					motsParCategorie.computeIfAbsent("Toutes", k -> new ArrayList<>()).add(ligne);

					if (!categories.contains(cat)) {
						categories.add(cat);
					}
				}
			}
			if (!categories.contains("Toutes")) {
				categories.add(0, "Toutes");
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public List<String> getCategories() {
		return categories;
	}

	public void setCategorieSelectionnee(String categorie) {
		if (categories.contains(categorie)) {
			this.categorieSelectionnee = categorie;
		}
	}

	/**
	 * Methode qui initialise le mot a trouver et la proposition qui sera faite a
	 * l'utilisateur
	 */
	public void genererMotCorrect() {
		List<String> candidats = motsParCategorie.getOrDefault(categorieSelectionnee, motsParCategorie.get("Toutes"));
		if (candidats == null || candidats.isEmpty()) {
			// Fallback or error
			System.err.println("Aucun mot trouvé pour la catégorie " + categorieSelectionnee);
			return;
		}

		Random r = new Random();
		String chosenLine;
		String wordValue;
		String category;

		do {
			int n = r.nextInt(candidats.size());
			chosenLine = candidats.get(n);
			String[] parts = chosenLine.split(";");
			wordValue = parts[0];
			category = parts.length > 1 ? parts[1] : "Général";

			// Avoid infinite loop if all words played
			if (motDejaChoisis.contains(wordValue) && motDejaChoisis.size() < candidats.size()) {
				continue;
			} else {
				break;
			}
		} while (true);

		motCorrect = new Mot(wordValue, category);
		motDejaChoisis.add(motCorrect.getValeur());
		String actuel = motCorrect.getValeur().substring(0, 1);
		for (int i = 1; i < motCorrect.getLongueur(); i++)
			actuel += "*";
		lettresActuelles = actuel.toCharArray();
		setChanged();
		notifyObservers();
	}

	// Deprecated but kept for compatibility just in case
	public String choisirMot(int n) {
		return "";
	}

	/**
	 * Met a jour le mot actuel en fonction des bonnes propositions faites par le
	 * joueur
	 */
	public void updateActuel() {
		String actuel = "";
		for (int i = 0; i < lettresActuelles.length; i++) {
			actuel += lettresActuelles[i];
		}
		motActuel = actuel;
		setChanged();
		notifyObservers();
	}

	/**
	 * Methode qui s'occupe du traitement de la proposition faite par le joueur(pas
	 * complete pour l'instant)
	 * 
	 * @param mot proposition du joueur
	 */
	public boolean TraitementProposition(Mot mot) throws IOException {
		// Validate word first
		if (validator != null && !validator.validate(mot.getValeur())) {
			throw new IOException("Mot invalide (inexistant ou incorrect)");
		}

		boolean bon = false;
		joueurCourant.setEssaisRestants(joueurCourant.getEssaisRestants() - 1);
		if (motCorrect.getValeur().equals(mot.getValeur())) {
			joueurCourant.addScore();
			joueurCourant.incrementerPartiesGagnees();
			bon = true;
			motTrouve = true;
			joueurCourant.incrementerPartiesJouees();
		} else {
			traiterLettres(mot);
			updateActuel();

			if (!motTrouve) {
				// Reveal a hint on wrong guess
				revelerIndice();
				if (joueurCourant.getEssaisRestants() <= 0) {
					joueurCourant.incrementerPartiesJouees();
				}
				if (modeMulti) {
					changerJoueur();
				}
			}
		}
		return bon;
	}

	/**
	 * Reveals a random unrevealed letter as a hint
	 */
	public void revelerIndice() {
		if (motCorrect == null || lettresActuelles == null)
			return;

		List<Integer> indicesCaches = new ArrayList<>();
		String valCorrecte = motCorrect.getValeur();

		for (int i = 0; i < lettresActuelles.length; i++) {
			if (lettresActuelles[i] == '*') {
				indicesCaches.add(i);
			}
		}

		if (!indicesCaches.isEmpty()) {
			int randomIndex = indicesCaches.get(new Random().nextInt(indicesCaches.size()));
			lettresActuelles[randomIndex] = valCorrecte.charAt(randomIndex);
			updateActuel();
		}
	}

	/**
	 * Methode de traitement des lettres du mot proposÃ©es par le joueur
	 * 
	 * @param mot proposition qui sera traitee
	 */
	public void traiterLettres(Mot mot) {
		String s = mot.getValeur();
		String m = motCorrect.getValeur();
		char lettres[] = s.toCharArray();
		char lettresATrouver[] = m.toCharArray();
		for (int i = 0; i < lettres.length; i++) {
			if (m.indexOf(lettres[i]) != -1) {
				int occ1 = occurence(lettres[i], lettresActuelles);
				int occ2 = occurence(lettres[i], lettresATrouver);
				if (lettres[i] == (lettresATrouver[i])) {
					lettresActuelles[i] = lettres[i];
					lettres[i] = ' ';
				} else if (occ2 != occ1) {
					lettres[i] = ' ';
				}
			}
		}
	}

	/**
	 * Methode qui nous donne le nombre d'occurences d'une lettre dans les chaines
	 * 
	 * @param c  le caractere dont on veut le nombre d'occurences
	 * @param ch la chaine de caracteres (tableau)
	 * @return le nombre d'occurences
	 */
	private int occurence(char c, char[] ch) {
		int res = 0;
		int i = 0;
		while (i < ch.length) {
			if (ch[i] == c)
				res++;
			i++;
		}
		return res;
	}

	@Override
	public String toString() {
		String s = "";
		s += "Les informations de la partie sont\n";
		s += getJoueur().toString();
		return s;
	}

	public Joueur getJoueur() {
		return joueurCourant;
	}

	public Joueur getJoueur1() {
		return joueur1;
	}

	public Joueur getJoueur2() {
		return joueur2;
	}

	public void activerModeMulti() {
		this.modeMulti = true;
		this.joueur2 = new Joueur();
	}

	public void changerJoueur() {
		if (joueurCourant == joueur1) {
			joueurCourant = joueur2;
		} else {
			joueurCourant = joueur1;
		}
		setChanged();
		notifyObservers();
	}

	public boolean isModeMulti() {
		return modeMulti;
	}

	public void setJoueur(Joueur j1) {
		this.joueur1 = j1;
	}

	public String getProposition() {
		return proposition;
	}

	public void setProposition(String proposition) {
		this.proposition = proposition;
		setChanged();
		notifyObservers();
	}

	public Mot getMotCorrect() {
		return motCorrect;
	}

	public void setMotCorrect(Mot motCorrect) {
		this.motCorrect = motCorrect;
		setChanged();
		notifyObservers();
	}

	public String getMotActuel() {
		return motActuel;
	}

	public void setMotActuel(String motActuel) {
		this.motActuel = motActuel;
		setChanged();
		notifyObservers();
	}

	public void resetJeu() {
		joueur1.setEssaisRestants(5);
		if (modeMulti && joueur2 != null) {
			joueur2.setEssaisRestants(5);
			joueurCourant = joueur1;
		}
		motTrouve = false;
	}

	public boolean isMotTrouve() {
		return motTrouve;
	}

	public void setMotTrouve(boolean motTrouve) {
		this.motTrouve = motTrouve;
	}

	public char[] getLettresActuelles() {
		return lettresActuelles;
	}

	public void setLettresActuelles(char[] lettresActuelles) {
		this.lettresActuelles = lettresActuelles;
		setChanged();
		notifyObservers();
	}

}
