package me.basel.ecommerce.Model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Product {

    @NotEmpty(message = "ID must not be empty")
    private String id;

    @NotEmpty(message = "Name must not be empty")
    @Size(min = 4, message = "Name length must be more than 3")
    private String name;

    @Positive(message = "Price must be more than 0")
    private double price;

    @NotEmpty(message = "Category ID must not be empty")
    private String categoryId;
}
