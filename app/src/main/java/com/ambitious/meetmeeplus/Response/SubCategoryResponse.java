package com.ambitious.meetmeeplus.Response;

import com.ambitious.meetmeeplus.Result.CategoryResult;
import com.ambitious.meetmeeplus.Result.SubCategoryResult;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SubCategoryResponse {
    @SerializedName("result")
    @Expose
    private List<SubCategoryResult> result = null;
    @SerializedName("category")
    @Expose
    private CategoryResult category;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("status")
    @Expose
    private Integer status;

    public List<SubCategoryResult> getResult() {
        return result;
    }

    public void setResult(List<SubCategoryResult> result) {
        this.result = result;
    }

    public CategoryResult getCategory() {
        return category;
    }

    public void setCategory(CategoryResult category) {
        this.category = category;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
