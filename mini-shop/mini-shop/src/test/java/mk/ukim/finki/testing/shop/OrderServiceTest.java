package mk.ukim.finki.testing.shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class) //ovozmozuva Mockito da gi podgotvi mock objektite za sekoj test
class OrderServiceTest {

    @Mock //sozdava kontolirani zamenski objekti za interfejsite bez da ni treba baza na pod ili isprakjanje izvestuvanje
    private ProductRepository products;

    @Mock
    private OrderRepository orders;

    @Mock
    private OrderNotifier notifier;

    private PriceCalculator calculator; //ne go pravime Mock bidejki sakame da ja koristime negovata vistinska logika za presmetuvanje
    private OrderService orderService;

    @BeforeEach //ja izvrsuva setUp() pred sekoj test za sekoj test da dobie nov OrderService
    void setUp() {
        calculator = new PriceCalculator();
        orderService = new OrderService(
                products,
                orders,
                notifier,
                calculator
        );
    }

    @Test
    void placesOrderSuccessfully() {
        Product product = new Product("P001", 1_000, 10); //proizvod so cena od 1000 centi i zaliha od 10 parcinja

        when(products.findByCode("P001"))
                .thenReturn(Optional.of(product)); //so ova mu kazuvame na mock repoto deka proizvodot P001 postoi

        Order result = orderService.placeOrder( //povikuvame placeOrder() za klientot da naraca 2 parcinja
                "customer1",
                "P001",
                2,
                false
        );

        assertEquals("customer1", result.customerId()); //proveruvame dali narackata gi ima ocekuvanite pod i vkupnata cena 2500
        assertEquals("P001", result.productCode());
        assertEquals(2, result.quantity());
        assertEquals(2_500, result.totalCents());

        verify(orders).save(result); //proveruvame dali narackata e zacuvana i dali e ispratena potvrda
        verify(notifier).sendConfirmation(result);

        verify(notifier, org.mockito.Mockito.times(1)).sendConfirmation(result); //dopolnitelna proverka vo istiot test, proveruva dali metodot bil povikan, proveruva deka bil povikan tocnoe ednas
    }

    @Test
    void throwsExceptionWhenProductDoesNotExist() {
        when(products.findByCode("P999"))
                .thenReturn(Optional.empty()); //simulira situacija vo koja repoto ne go pronaogja proizvodot

        assertThrows( //proveruva dali placeOrder() ja frla ocekuvanata productnotfoundexc
                ProductNotFoundException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        "P999",
                        1,
                        false
                )
        );
    }

    @Test
    void throwsExceptionWhenStockIsInsufficient() {
        Product product = new Product("P001", 1_000, 2); //P001 ima samo 2 parcinja na zaliha

        when(products.findByCode("P001"))
                .thenReturn(Optional.of(product));

        assertThrows( //klientot se obiduva da naraca 3 parcinja
                InsufficientStockException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        "P001",
                        3,
                        false
                )
        );
    }

    @Test
    void throwsExceptionWhenCustomerIdIsBlank() {
        assertThrows( //ne smee prazno id na klientot
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        " ",
                        "P001",
                        1,
                        false
                )
        );
    }

    @Test
    void throwsExceptionWhenProductCodeIsBlank() {
        assertThrows( //prazno mesto na proizvodot ne smee
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        " ",
                        1,
                        false
                )
        );
    }

    @Test
    void throwsExceptionWhenQuantityIsZero() {
        assertThrows( //kolicina 0 ne smee
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        "P001",
                        0,
                        false
                )
        );
    }

    @Test
    void throwsExceptionWhenQuantityExceedsMaximum() {
        assertThrows( //nevalidna 101 kolicina ne smee
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        "P001",
                        101,
                        false
                )
        );
    }

    @Test
    void doesNotSaveOrderWhenCustomerIdIsBlank() {
        assertThrows( //proveruva deka prazno id ne smee
                IllegalArgumentException.class,
                () -> orderService.placeOrder(
                        " ",
                        "P001",
                        1,
                        false
                )
        );

        verify(orders, never()).save( //never() proveruva deka orders.save() voopsto ne e povikan
                org.mockito.ArgumentMatchers.any(Order.class)
        );

        verify(notifier, never()).sendConfirmation( //never() proveruva deka ne e ispratena potvrda za nevalidna naracka
                org.mockito.ArgumentMatchers.any(Order.class)
        );
    }

    @Test
    void doesNotSendConfirmationWhenSavingOrderFails() {
        Product product = new Product("P001", 1_000, 10);

        when(products.findByCode("P001"))
                .thenReturn(Optional.of(product));

        doThrow(new IllegalStateException("Cannot save order"))
                .when(orders)
                .save(org.mockito.ArgumentMatchers.any(Order.class)); //mockito simulira neuspesno zacuvuvanje

        assertThrows( //proveruva deka isklucokot se prenesuva
                IllegalStateException.class,
                () -> orderService.placeOrder(
                        "customer1",
                        "P001",
                        1,
                        false
                )
        );

        verify(notifier, never()).sendConfirmation( //proveruva deka ne se isprakja potvrda za naracka sto ne e zacuvana
                org.mockito.ArgumentMatchers.any(Order.class)
        );
    }









}
