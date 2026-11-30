package mk.ukim.finki.testing.shop;

import java.util.Objects;
//import java.util.ArrayList; //nepotreben import

public class OrderService {

    private final ProductRepository products;
    private final OrderRepository orders;
    private final OrderNotifier notifier;
    private final PriceCalculator calculator;
    private static final int MAX_QUANTITY = 100; //nova dodadena konstanta za brojot 100

    public OrderService(ProductRepository products, OrderRepository orders,
                        OrderNotifier notifier, PriceCalculator calculator) {
        this.products = Objects.requireNonNull(products);
        this.orders = Objects.requireNonNull(orders);
        this.notifier = Objects.requireNonNull(notifier);
        this.calculator = Objects.requireNonNull(calculator);
    }

    public Order placeOrder(String customerId, String productCode,
                            int quantity, boolean premiumCustomer) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be blank");
        }
        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException("Product code must not be blank");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) { //zamena na 100 so MAX_QUANTITY
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }

        Product product = products.findByCode(productCode)
                .orElseThrow(() -> new ProductNotFoundException(productCode));
        if (quantity > product.availableQuantity()) {
            throw new InsufficientStockException(quantity, product.availableQuantity());
        }

        int total = calculator.calculateTotal(product.unitPriceCents(), quantity, premiumCustomer);
        Order order = new Order(customerId, productCode, quantity, total);
        orders.save(order);
        notifier.sendConfirmation(order);
        return order;
    }
}

//vo checkstyle imavme magicnumber koj sto proveruva dali vo kodot ima broevi sto treba da bidat pretstaveni so imenuvani
//konstanti, tuka bese brojot 100 koj sto ja oznacuva max dozvolenata kolicina vo edna naracka, i zatoa namesto direktno
//da go zapiseme brojot 100 sozdavame konstanta MAX_QUANTITY = 100 i nea ja upotrebuvame vo uslovot
//prvata proverka prijavi 10 prekrsuvanja a po popravka na ovaa klasa prijavi 9
