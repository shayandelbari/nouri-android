package com.shayanalejandra.nouri.data.shared;

/**
 * The allergens the app knows, as stored by the backend (entity.shared.Allergen).
 * Shared by every feature that shows food: a client's allergen filter now, postings later.
 * Names must match the backend's, because Gson matches JSON strings to these names.
 */
public enum Allergen {
    PEANUTS,
    TREE_NUTS,
    SESAME,
    MILK,
    EGGS,
    FISH,
    CRUSTACEANS_SHELLFISH,
    SOY,
    WHEAT_GLUTEN,
    MUSTARD,
    SULPHITES
}
