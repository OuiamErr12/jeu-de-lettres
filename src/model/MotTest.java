package model;

import static org.junit.Assert.*;
import org.junit.Test;

public class MotTest {

	@Test
	public void test() {
		Mot test1 = new Mot("abrise");
		assertEquals("ABRISE", test1.getValeur());
	}

}
