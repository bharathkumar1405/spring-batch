package com.iqvia.cmp.importtool.service;


import org.jasypt.util.text.AES256TextEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PasswordEncryptionService {

    public static final Logger log = LoggerFactory.getLogger(PasswordEncryptionService.class);

    private static AES256TextEncryptor encryptor;

    public PasswordEncryptionService(@Value("${jasypt.encryptor.password}") String secretPassword) {
        encryptor = new AES256TextEncryptor();
        encryptor.setPassword(secretPassword);
    }

    public static String encrypt(String password){
        return encryptor.encrypt(password);
    }

    public static String decrypt(String encryptedPassword){
        return encryptor.decrypt(encryptedPassword);
    }
}
