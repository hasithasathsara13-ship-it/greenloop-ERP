package models;

/**
 * POJO representing a packaging product in the GreenLoop ERP system.
 * Maps to the 'Products' table in the database.
 */
public class Product {

    private int id;
    private String name;
    private double price;
    private int ecoRating; // 1 to 5

    /**
     * Empty constructor for frameworks and manual instantiation.
     */
    public Product() {
    }

    /**
     * Parameterized constructor to create a fully initialized Product.
     *
     * @param id        the unique product identifier
     * @param name      the product name
     * @param price     the product price
     * @param ecoRating the eco-friendliness rating (1-5)
     */
    public Product(int id, String name, double price, int ecoRating) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ecoRating = ecoRating;
    }

    // ==================== Getters ====================

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getEcoRating() {
        return ecoRating;
    }

    // ==================== Setters ====================

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setEcoRating(int ecoRating) {
        this.ecoRating = ecoRating;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", ecoRating=" + ecoRating +
                '}';
    }
}
