package mk.ukim.finki.testing.shop;

/** Calculates the total for an order containing one product type. All amounts are cents. */
public class PriceCalculator {

    //novi dodadeni konstanti
    private static final int MIN_UNIT_PRICE_CENTS = 1; //najniska dozvolena cena
    private static final int MAX_UNIT_PRICE_CENTS = 1_000_000; //najvisoka dozvolena cena
    private static final int MIN_QUANTITY = 1; //najmala dozvolena kolicina
    private static final int MAX_QUANTITY = 100; //najgolema dozvolena kolicina
    private static final int PREMIUM_DISCOUNT_PERCENT = 10; //popust od 10% za premium klienti
    private static final int PERCENT_BASE = 100; //osnova 100 za presmetuvanje procenti
    private static final int SHIPPING_COST_CENTS = 500; //redovna isporaka od 500 centi
    private static final int FREE_SHIPPING_THRESHOLD_CENTS = 5_000; //granica od 5000 centi za besplatna isporaka

    public int calculateTotal(int unitPriceCents, int quantity, boolean premiumCustomer) {
        if (unitPriceCents < MIN_UNIT_PRICE_CENTS || unitPriceCents > MAX_UNIT_PRICE_CENTS) {
            throw new IllegalArgumentException("Unit price must be between 1 and 1000000 cents");
        }
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }

        int subtotal = unitPriceCents * quantity;
        int discountedSubtotal;
        if (premiumCustomer == true) {
            discountedSubtotal = subtotal * (PERCENT_BASE - PREMIUM_DISCOUNT_PERCENT) / PERCENT_BASE;
        } else {
            discountedSubtotal = subtotal;
        }
        int shipping = SHIPPING_COST_CENTS;
        if (discountedSubtotal >= FREE_SHIPPING_THRESHOLD_CENTS) { //needbraces - if mora da ima {}, i zamena na 5000 so konstanta
            shipping = 0;
        }
        return discountedSubtotal + shipping;
    }
}
//dodavanje na novi konstanti i nivna zamena vo kodot
//ako klientot e premiumCustomer formulata stanuva discountedSubtotal=subtotal*(100-10)/100, mnozime so 90 i delime so 100
//zatoa sto klientot plakja 90% od org cena otkako kje mu se odzeme 10% popust
//od 8 ostanati prekrsuvanja tuka popravivme 7, 6 bea za magicnumber i 1 za needbraces
