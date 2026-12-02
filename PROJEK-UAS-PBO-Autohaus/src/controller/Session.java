package controller;

import model.Seller;

// Menyimpan seller yang sedang login
public class Session {
    private static Seller seller;

    public static Seller getSeller() { return seller; }
    public static void setSeller(Seller s) { seller = s; }
    public static void clear() { seller = null; }
}
