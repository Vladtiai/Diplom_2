package ru.praktikum;

import java.util.List;

public class Orders {
    private List<String> ingredients;

    public Orders(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getIngredients(){
        return ingredients;
    }


}
