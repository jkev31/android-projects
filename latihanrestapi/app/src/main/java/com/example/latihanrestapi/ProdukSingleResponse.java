package com.example.latihanrestapi;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

// method show & store di ProductController
public class ProdukSingleResponse {

    // deklarasi
    @SerializedName("success")
    @Expose
    private Boolean success;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("data")
    @Expose
    private Datum data; // data berupa satu object, jadi tipenya Datum


    // getter
    public Boolean getSuccess() { return success; }
    public String getMessage() { return message; }
    public Datum getData() { return data; }
}
