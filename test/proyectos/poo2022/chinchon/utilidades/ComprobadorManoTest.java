package proyectos.poo2022.chinchon.utilidades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static proyectos.poo2022.chinchon.enumerados.Palo.BASTO;
import static proyectos.poo2022.chinchon.enumerados.Palo.COPA;
import static proyectos.poo2022.chinchon.enumerados.Palo.ESPADA;
import static proyectos.poo2022.chinchon.enumerados.Palo.ORO;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import proyectos.poo2022.chinchon.enumerados.Palo;
import proyectos.poo2022.chinchon.modelo.Carta;

class ComprobadorManoTest {

	@ParameterizedTest(name = "{0}")
	@MethodSource("manosCerrables")
	void esListaCerrableAceptaManosArmadas(String caso, List<Carta> mano) {
		assertTrue(ComprobadorMano.esListaCerrable(mano));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("manosNoCerrables")
	void esListaCerrableRechazaManosSinArmar(String caso, List<Carta> mano) {
		assertFalse(ComprobadorMano.esListaCerrable(mano));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("casosCartasNoUsadas")
	void cartasNoUsadasDevuelveLasQueNoFormanJuego(String caso, List<Carta> mano, Set<Carta> esperadas) {
		assertEquals(esperadas, new HashSet<>(ComprobadorMano.cartasNoUsadas(mano)));
	}

	static Stream<Arguments> manosCerrables() {
		return Stream.of(
				arguments("Escala de 7 cartas", List.of(
						carta(ORO, 1), carta(ORO, 2), carta(ORO, 3), carta(ORO, 4),
						carta(ORO, 5), carta(ORO, 6), carta(ORO, 7))),
				arguments("2 escalas (4 y 3 cartas)", List.of(
						carta(ORO, 1), carta(ORO, 2), carta(ORO, 3), carta(ORO, 4),
						carta(ESPADA, 5), carta(ESPADA, 6), carta(ESPADA, 7))),
				arguments("Escala de 4 + trío de 9", List.of(
						carta(ORO, 3), carta(ORO, 4), carta(ORO, 5), carta(ORO, 6),
						carta(ESPADA, 9), carta(COPA, 9), carta(BASTO, 9))),
				arguments("Trío + cuarteto", List.of(
						carta(ORO, 7), carta(ESPADA, 7), carta(COPA, 7),
						carta(BASTO, 8), carta(ORO, 8), carta(COPA, 8), carta(ESPADA, 8))),
				arguments("Escala de 4 + trío de 10", List.of(
						carta(ESPADA, 5), carta(ESPADA, 6), carta(ESPADA, 7), carta(ESPADA, 8),
						carta(ORO, 10), carta(COPA, 10), carta(BASTO, 10))),
				arguments("Trío y escala que comparten cartas, se puede", List.of(
						carta(ORO, 5), carta(ORO, 6), carta(ORO, 7), carta(ORO, 8),
						carta(COPA, 5), carta(ESPADA, 5), carta(BASTO, 9))),
				arguments("Trío y 2 escalas que comparten cartas, se puede, 1 sobra", List.of(
						carta(ORO, 5), carta(ORO, 6), carta(ORO, 7),
						carta(BASTO, 4), carta(BASTO, 5), carta(BASTO, 6),
						carta(COPA, 5))));
	}

	static Stream<Arguments> manosNoCerrables() {
		return Stream.of(
				arguments("Trío y escala que comparten carta, no se puede", List.of(
						carta(ORO, 5), carta(ORO, 6), carta(ORO, 7),
						carta(COPA, 5), carta(BASTO, 9), carta(ESPADA, 2), carta(ESPADA, 5))),
				arguments("Escala incompleta", List.of(
						carta(ORO, 3), carta(ORO, 5), carta(ORO, 6), carta(ORO, 7),
						carta(COPA, 2), carta(ESPADA, 4), carta(BASTO, 9))),
				arguments("Dos pares y carta suelta", List.of(
						carta(ORO, 2), carta(COPA, 2), carta(ORO, 9), carta(COPA, 9),
						carta(ESPADA, 7), carta(BASTO, 11), carta(BASTO, 3))));
	}

	static Stream<Arguments> casosCartasNoUsadas() {
		return Stream.of(
				arguments("Escalera de 2 cartas (no válida), resto sueltas",
						List.of(carta(ORO, 3), carta(ORO, 4), carta(BASTO, 1), carta(COPA, 5),
								carta(ESPADA, 7), carta(ESPADA, 11), carta(COPA, 12)),
						Set.of(carta(ORO, 3), carta(ORO, 4), carta(BASTO, 1), carta(COPA, 5),
								carta(ESPADA, 7), carta(ESPADA, 11), carta(COPA, 12))),
				arguments("Escalera de 3 cartas válida",
						List.of(carta(ORO, 3), carta(ORO, 4), carta(ORO, 5),
								carta(BASTO, 9), carta(COPA, 11), carta(ESPADA, 7), carta(COPA, 2)),
						Set.of(carta(BASTO, 9), carta(COPA, 11), carta(ESPADA, 7), carta(COPA, 2))),
				arguments("Escalera de 5 cartas válida",
						List.of(carta(BASTO, 2), carta(BASTO, 3), carta(BASTO, 4), carta(BASTO, 5),
								carta(BASTO, 6), carta(COPA, 1), carta(ESPADA, 7)),
						Set.of(carta(COPA, 1), carta(ESPADA, 7))),
				arguments("Dos tríos",
						List.of(carta(ORO, 7), carta(ESPADA, 7), carta(COPA, 7),
								carta(ORO, 9), carta(COPA, 9), carta(BASTO, 9), carta(ESPADA, 5)),
						Set.of(carta(ESPADA, 5))),
				arguments("Un trío y un cuarteto",
						List.of(carta(ORO, 6), carta(ESPADA, 6), carta(COPA, 6),
								carta(BASTO, 8), carta(COPA, 8), carta(ORO, 8), carta(ESPADA, 8)),
						Set.of()),
				arguments("Trío y escalera",
						List.of(carta(COPA, 3), carta(COPA, 4), carta(COPA, 5),
								carta(ESPADA, 11), carta(COPA, 11), carta(BASTO, 11), carta(ORO, 1)),
						Set.of(carta(ORO, 1))));
	}

	private static Carta carta(Palo palo, int numero) {
		return new Carta(palo, numero);
	}
}
