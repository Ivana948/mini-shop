package mk.ukim.finki.testing.shop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    @Test
    void createsProductWithValidData() {
        Product product = new Product("P001", 1_000, 10); //sozdavame proizvod so kod P001, cena 1000 centi i zaliha od 10 parcinja

        assertEquals("P001", product.code()); //so assertEquals proveruvame dali site tri vrednosti se zacuvani pravilno
        assertEquals(1_000, product.unitPriceCents());
        assertEquals(10, product.availableQuantity());
    }

    @Test
    void throwsExceptionWhenProductCodeIsBlank() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product("", 1_000, 10) //ocekuvame sozdavanje na proizvod so prazen kod "" da predizvika illegalargexc
        );
    }

    @Test
    void throwsExceptionWhenProductPriceIsZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product("P001", 0, 10) //ocekuvame deka proizvod so cena 0 nema da se sozdade
        );
    }

    @Test
    void throwsExceptionWhenProductPriceExceedsMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product("P001", 1_000_001, 10) //ovaa cena e nad maksimalnata dozvolena cena
        );
    }

    @Test
    void throwsExceptionWhenAvailableQuantityIsNegative() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Product("P001", 1_000, -1) //negativna dostapna kolicina
        );
    }


}
