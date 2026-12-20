package dev.reorder;

import jakarta.persistence.*;

@Entity
public class StockItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    private int quantity;
    private int reorderPoint;
    @Version
    private long version;

    protected StockItem() {}

    StockItem(String name, int quantity, int reorderPoint) {
        this.name = name.strip();
        this.quantity = quantity;
        this.reorderPoint = reorderPoint;
    }

    void count(int quantity) { this.quantity = quantity; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public int getReorderPoint() { return reorderPoint; }
    public boolean isReorderNeeded() { return quantity <= reorderPoint; }
}
