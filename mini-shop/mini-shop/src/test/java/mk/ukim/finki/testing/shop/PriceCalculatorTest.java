package mk.ukim.finki.testing.shop;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

class PriceCalculatorTest {

    @Test //mu kazhuva na junit deka ova e test metod sto treba da se izvrsi
    void regularCustomerPaysFullPricePlusShipping() {
        PriceCalculator calculator = new PriceCalculator(); //objekt od klasata sto ja testirame

        int result = calculator.calculateTotal(1_000, 2, false); //povikuva funkcija so tri vlezni vrednosti, cenata na edno parce e 1000centi, klientot kupuva 2 parcinja, klientot ne e premium

        assertEquals(2_500, result); //proveruva dali vistinskiot rezultat e 2500 centi, 2 parcinja se 1000*2=2000 centi, klientot ne e premium pa nema popust, isporaka od 500 centi=2500 centi
    }

    @Test
    void premiumCustomerGetsTenPercentDiscount() {
        PriceCalculator calculator = new PriceCalculator();

        int result = calculator.calculateTotal(1_000, 2, true);

        assertEquals(2_300, result); //dve parcinja se 2*1000=2000 centi, popust 10% odnosno 200 centi, ostanuvaat 1800 centi, isporaka 500 centi=2300 centi
    }


    @Test
    void freeShippingAppliesWhenDiscountedSubtotalIsAtLeast5000() {
        PriceCalculator calculator = new PriceCalculator();

        int result = calculator.calculateTotal(2_500, 2, false);

        assertEquals(5_000, result); //dve parcinja se 2500*2=5000 centi, ne e premium, besplatna isporaka=5000 centi
    }


    @Test
    void throwsExceptionWhenUnitPriceIsZero() {
        PriceCalculator calculator = new PriceCalculator();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTotal(0, 2, false) //povikuva funkcija so cena od 0 centi, toa e nevalidno pa treba da frli illegalargexc
        );
    }


    @Test
    void throwsExceptionWhenQuantityExceedsMaximum() {
        PriceCalculator calculator = new PriceCalculator();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTotal(1_000, 101, false) //validna cena od 1000 centi, nevalidna kolicina,
        );
    }


    @ParameterizedTest //istiot test kje se izvrsi povekje pati so razlicni vrednosti
    @ValueSource(ints = {0, 1_000_001}) //mu dava dve vrednosti na testot 0 i 1000001
    void throwsExceptionForInvalidUnitPrices(int unitPriceCents) { //ja prima vrednosta za sekoe izvrsuvanje
        PriceCalculator calculator = new PriceCalculator();

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTotal(unitPriceCents, 2, false) //proveruva dali za sekoja vrednost se frla illegalargexc
        );
    }


    @ParameterizedTest
    @CsvSource({ //sekoj red pretstavuva posebno izvrsuvanje
            "1000, 1, 1500",
            "1000, 2, 2500",
            "2000, 2, 4500"
    })
    void calculatesTotalForRegularCustomer(int unitPriceCents, int quantity, int expectedTotal) { //tri vrednosti, cena na edno parce, broj na parcinja, ocekuvana vkupna cena
        PriceCalculator calculator = new PriceCalculator();

        int result = calculator.calculateTotal(unitPriceCents, quantity, false);

        assertEquals(expectedTotal, result);
    }

}
