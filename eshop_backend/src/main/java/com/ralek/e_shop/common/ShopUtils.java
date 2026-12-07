package com.ralek.e_shop.common;

import java.util.ArrayList;
import java.util.List;

public final class ShopUtils {

    public static final String SHOP_CURRENCY = "EUR";

    private ShopUtils(){}

    public static String normalize(String text){

        return text.trim().replaceAll("\\s+"," ");
    }

    public static String removeWhiteSpace(String text){

        return text.replaceAll("\\s+", "");
    }

}
