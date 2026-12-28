/*
 * Projet : EduSphere
 * Fichier : ProfilePhotoStore.java
 * Description : Enregistre, lit et supprime la photo de profil. L'image choisie est
 *               copiée (réduite et recadrée en carré) dans le stockage interne de
 *               l'application : elle reste disponible après la fermeture de l'app,
 *               même si l'original est supprimé de la galerie.
 * Responsable(s) :
 * - Er-raqui Abdelouafi
 */
package com.example.edusphere.profile;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ProfilePhotoStore {

    /** Résultat rendu sur le thread principal : on peut y modifier les vues. */
    public interface Callback<T> {
        void onResult(T result);
    }

    private static final String TAG = "ProfilePhotoStore";
    private static final String FOLDER = "profile_photos";
    /** Côté maximal de l'image enregistrée, en pixels. */
    private static final int SIZE = 512;

    /**
     * Lire et décoder une image est long : on le fait dans un thread secondaire.
     * Un seul thread = les opérations s'exécutent dans l'ordre où elles sont demandées.
     */
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private ProfilePhotoStore() {
        // Classe utilitaire : pas d'instance.
    }

    /** Copie l'image choisie pour cet utilisateur. Résultat : true si l'enregistrement a réussi. */
    public static void save(Context context, Uri source, String username, Callback<Boolean> callback) {
        // Contexte de l'application : il survit à une rotation, contrairement à l'Activity.
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            boolean saved = false;
            try {
                write(decodeSquare(app.getContentResolver(), source), fileFor(app, username));
                saved = true;
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                // Image illisible, accès refusé, stockage plein... : l'ancienne photo est conservée.
                Log.e(TAG, "Impossible d'enregistrer la photo", e);
            }
            boolean result = saved;
            MAIN_THREAD.post(() -> callback.onResult(result));
        });
    }

    /** Lit la photo enregistrée. Résultat : null si l'utilisateur n'en a pas. */
    public static void load(Context context, String username, Callback<Bitmap> callback) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            // decodeFile() retourne null si le fichier n'existe pas.
            Bitmap photo = BitmapFactory.decodeFile(fileFor(app, username).getPath());
            MAIN_THREAD.post(() -> callback.onResult(photo));
        });
    }

    /** Supprime la photo (compte supprimé, ou nouveau compte qui reprend un ancien nom). */
    public static void delete(Context context, String username) {
        Context app = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            File file = fileFor(app, username);
            if (file.exists() && !file.delete()) {
                Log.w(TAG, "Photo non supprimée");
            }
        });
    }

    // ------------------------------------------------------------ travail interne

    /** Un fichier par utilisateur. Uri.encode() neutralise les caractères interdits comme « / ». */
    private static File fileFor(Context context, String username) {
        String name = Uri.encode(username.toLowerCase(Locale.ROOT)) + ".jpg";
        return new File(new File(context.getFilesDir(), FOLDER), name);
    }

    /** Décode l'image à taille réduite, la remet à l'endroit et garde le carré central. */
    private static Bitmap decodeSquare(ContentResolver resolver, Uri uri) throws IOException {
        // 1re lecture : seulement les dimensions, sans charger les pixels en mémoire.
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream in = open(resolver, uri)) {
            BitmapFactory.decodeStream(in, null, options);
        }

        // 2e lecture : image divisée par 2, 4, 8... pour économiser la mémoire.
        int smallestSide = Math.min(options.outWidth, options.outHeight);
        options.inSampleSize = 1;
        while (smallestSide / (options.inSampleSize * 2) >= SIZE) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        Bitmap image;
        try (InputStream in = open(resolver, uri)) {
            image = BitmapFactory.decodeStream(in, null, options);
        }
        if (image == null) {
            throw new IOException("Format d'image non reconnu");
        }

        int side = Math.min(image.getWidth(), image.getHeight());
        Matrix matrix = new Matrix();
        if (side > SIZE) {
            float scale = (float) SIZE / side;
            matrix.postScale(scale, scale);
        }
        matrix.postRotate(readRotation(resolver, uri));
        return Bitmap.createBitmap(image,
                (image.getWidth() - side) / 2, (image.getHeight() - side) / 2,
                side, side, matrix, true);
    }

    /** Beaucoup de téléphones enregistrent la photo couchée et notent l'angle dans les données EXIF. */
    private static int readRotation(ContentResolver resolver, Uri uri) {
        try (InputStream in = open(resolver, uri)) {
            int orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (IOException e) {
            return 0; // pas de données EXIF : l'image est déjà à l'endroit
        }
    }

    private static InputStream open(ContentResolver resolver, Uri uri) throws IOException {
        InputStream in = resolver.openInputStream(uri);
        if (in == null) {
            throw new IOException("Image inaccessible");
        }
        return in;
    }

    /** Écrit dans un fichier temporaire puis le renomme : jamais de photo à moitié écrite. */
    private static void write(Bitmap photo, File target) throws IOException {
        File folder = target.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Dossier non créé");
        }
        File temporary = new File(folder, target.getName() + ".tmp");
        try (OutputStream out = new FileOutputStream(temporary)) {
            if (!photo.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                throw new IOException("Compression impossible");
            }
        }
        if (!temporary.renameTo(target)) {
            throw new IOException("Photo non remplacée");
        }
    }
}
