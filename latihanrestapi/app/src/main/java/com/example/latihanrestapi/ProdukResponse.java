package com.example.latihanrestapi;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import javax.annotation.processing.Generated;

// method index di ProductController
@Generated("jsonschema2pojo")
public class ProdukResponse {
    @SerializedName("success")
    @Expose
    private Boolean success;
    @SerializedName("data")
    @Expose
    private List<Datum> data; // data berupa array, jadi tipenya List<Datum>

    // getter setter
    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }

    public List<Datum> getData() { return data; }
    public void setData(List<Datum> data) { this.data = data; }
}
