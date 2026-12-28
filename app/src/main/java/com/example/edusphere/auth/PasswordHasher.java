/*
 * Projet : EduSphere
 * Fichier : PasswordHasher.java
 * Description : Transforme un mot de passe en empreinte (hash) avant de l'enregistrer.
 *               Le mot de passe lui-même n'est jamais écrit dans la base : on ne peut
 *               pas le retrouver à partir de l'empreinte, seulement vérifier une saisie.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.auth;

import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordHasher {

    // PBKDF2 : fonction standard, volontairement lente pour gêner les essais en masse.
    // La variante SHA1 est la seule disponible à partir d'Android 7 (minSdk 24).
    private static final String ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATIONS = 10_000;
    private static final int KEY_BITS = 160;
    private static final int SALT_BYTES = 16;

    private PasswordHasher() {
        // Classe utilitaire : pas d'instance.
    }

    /** Retourne « sel:empreinte ». Le sel aléatoire donne deux empreintes différentes au même mot de passe. */
    static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return encode(salt) + ":" + encode(derive(password, salt));
    }

    /** Refait le calcul avec le même sel, puis compare les deux empreintes. */
    static boolean matches(String password, String stored) {
        String[] parts = stored.split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);
        byte[] expected = Base64.decode(parts[1], Base64.NO_WRAP);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            // Algorithme présent sur tous les appareils Android : ne doit pas arriver.
            throw new IllegalStateException(e);
        }
    }

    private static String encode(byte[] bytes) {
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }
}
