package com.ambitious.meetmeeplus.Result;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class CategoryResult {
    @SerializedName("category_id")
    @Expose
    private String categoryId;

    @SerializedName("category_name")
    @Expose
    private Object categoryName; // 🛠️ Zmenené na Object pre podporu oboch typov súčasne [1]

    @SerializedName("have_sub_category")
    @Expose
    private String haveSubCategory;
    @SerializedName("category_image")
    @Expose
    private String categoryImage;
    @SerializedName("status")
    @Expose
    private String status;
    @SerializedName("entrydt")
    @Expose
    private String entrydt;

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    // 🛠️ NOVÝ GETTER PRE BEZPEČNÝ PREKLAD (nikdy nespadne!) [1]
    public String getCategoryName(String currentLang) {
        if (categoryName == null) return "Unknown";

        // 1. Ak ide o starý databázový formát (čistý String) [1]
        if (categoryName instanceof String) {
            return (String) categoryName;
        }

        // 2. Ak ide o nový preložený formát (Map/Slovník) [1]
        if (categoryName instanceof Map) {
            Map<String, String> translations = (Map<String, String>) categoryName;

            // Skúsime nájsť preklad pre aktuálne vybraný jazyk [1]
            String translated = translations.get(currentLang);
            if (translated != null && !translated.isEmpty()) {
                return translated;
            }

            // Fallback: Ak preklad chýba, vrátime angličtinu ("en") [1]
            String enTranslation = translations.get("en");
            if (enTranslation != null && !enTranslation.isEmpty()) {
                return enTranslation;
            }

            // Poistka: Ak chýba aj EN, vrátime prvú dostupnú hodnotu v slovníku
            if (!translations.isEmpty()) {
                return translations.values().iterator().next();
            }
        }
        return "Unknown";
    }

    // 🛠️ SPÄTNÁ KOMPATIBILITA: Ak niekde v kóde voláš starý getCategoryName() bez parametra, predvolí sa EN [1]
    public String getCategoryName() {
        return getCategoryName("en");
    }

    public void setCategoryName(Object categoryName) {
        this.categoryName = categoryName;
    }

    public String getHaveSubCategory() {
        return haveSubCategory;
    }

    public void setHaveSubCategory(String haveSubCategory) {
        this.haveSubCategory = haveSubCategory;
    }

    public String getCategoryImage() {
        return categoryImage;
    }

    public void setCategoryImage(String categoryImage) {
        this.categoryImage = categoryImage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEntrydt() {
        return entrydt;
    }

    public void setEntrydt(String entrydt) {
        this.entrydt = entrydt;
    }
}
