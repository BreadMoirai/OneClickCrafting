package com.github.breadmoirai.oneclickcrafting.recipebook;

import com.github.breadmoirai.oneclickcrafting.item.OneClickItemStack;

/**
 * A recipe the player clicked, resolved to what the mod needs: an id (the recipe book's display id; 0 before 1.21.2,
 * which has none) and the item the recipe crafts.
 */
public record OneClickRecipe(int id, OneClickItemStack result) {
}
