package com.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class BookstoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }

    public static class Book {
        public int id;
        public String title;
        public String author;
        public int price;
        public int stock;

        public Book(int id, String title, String author, int price, int stock) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.price = price;
            this.stock = stock;
        }
    }

    public static class OrderItem {
        public int bookId;
        public int quantity;
    }

    public static class Order {
        public int id;
        public String customerName;
        public String address;
        public List items;
        public int totalAmount;
        public String createdAt;
    }

    private List books = new ArrayList(Arrays.asList(
        new Book(1, "Clean Code", "Robert C. Martin", 350000, 10),
        new Book(2, "Design Patterns", "Gang of Four", 420000, 5),
        new Book(3, "Nhà Giả Kim", "Paulo Coelho", 79000, 20),
        new Book(4, "Đắc Nhân Tâm", "Dale Carnegie", 86000, 15)
    ));

    private List orders = new ArrayList();

    @GetMapping("/books")
    public List getBooks(@RequestParam(defaultValue = "") String q) {
        String keyword = q.toLowerCase();
        List result = new ArrayList();
        for (Object obj : books) {
            Book b = (Book) obj;
            if (b.title.toLowerCase().contains(keyword) || b.author.toLowerCase().contains(keyword)) {
                result.add(b);
            }
        }
        return result;
    }

    @PostMapping("/orders")
    public Order createOrder(@RequestBody Order payload) {
        int totalAmount = 0;

        for (Object itemObj : payload.items) {
            Map item = (Map) itemObj;
            int bookId = (int) item.get("bookId");
            int qty = (int) item.get("quantity");

            for (Object bObj : books) {
                Book b = (Book) bObj;
                if (b.id == bookId) {
                    b.stock -= qty;
                    totalAmount += b.price * qty;
                }
            }
        }

        payload.id = orders.size() + 1;
        payload.totalAmount = totalAmount;
        payload.createdAt = new Date().toString();
        orders.add(payload);
        return payload;
    }

    @GetMapping("/orders")
    public List getOrders() {
        return orders;
    }
}