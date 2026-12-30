package web.products;

import java.math.BigDecimal;

/** A product with its name and price, as shown on the website. */
public record Product(String name, BigDecimal price) {
}