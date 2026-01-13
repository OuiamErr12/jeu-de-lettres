package model;

import static org.junit.Assert.*;
import org.junit.Test;

public class JoueurTest {

	@Test
	public void testPseudo() {
		Joueur joueur1 = new Joueur();
		joueur1.setPseudo("Patrick");
		assertEquals("Patrick", joueur1.getPseudo());
	}

	@Test
	public void testToString() {
		Joueur joueur1 = new Joueur();
		joueur1.setPseudo("Patrick");
		joueur1.addScore();
		assertEquals("Joueur =Patrick, score=1", joueur1.toString());

	}

	@Test
	public void testScore() {
		Joueur joueur1 = new Joueur();
		joueur1.addScore();
		joueur1.addScore();
		assertEquals(2, joueur1.getScore());

	}

}
