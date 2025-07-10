package com.Thusia.RestAPI;
import com.Thusia.RestAPI.Toolbox.Encryption.MD5;

public class tester {
    public static void main(String[] args) {
        String toEncrypt = "TTsT";
        String encrypted = MD5.encrypt(toEncrypt);
        System.out.println("Original: " + toEncrypt);
        System.out.println("Encrypted: " + encrypted);
    }
}