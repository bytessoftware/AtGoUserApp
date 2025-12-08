package in.atgo.atgouser.model;

import com.google.gson.annotations.SerializedName;


public class SpinnerModel {
    @SerializedName("price")
    Price price;
    @SerializedName("discount")
    int discount;

    public SpinnerModel(Price price, int discount) {
        this.price = price;
        this.discount = discount;
    }

    public Price getPrice() {
        return price;
    }

    public void setPrice(Price price) {
        this.price = price;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }
}
