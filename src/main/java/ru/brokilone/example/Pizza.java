package ru.brokilone.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pizza {
    private final List<String> toppings = new ArrayList<>();

    public void addTopping(String topping) {
        toppings.add(topping);
    }

    public List<String> getToppings() {
        return Collections.unmodifiableList(toppings);
    }
}
