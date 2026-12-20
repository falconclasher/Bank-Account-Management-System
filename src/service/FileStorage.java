package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import model.Account;

/** Saves and loads all accounts using Java object serialization (file I/O). */
public final class FileStorage {
    private FileStorage() {
    }

    public static void save(ArrayList<Account> accounts, File file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(accounts);
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Account> load(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Account>) in.readObject();
        }
    }
}
