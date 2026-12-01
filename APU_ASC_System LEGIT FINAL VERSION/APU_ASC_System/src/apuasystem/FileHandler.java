package apuasystem;

import java.io.*;
import java.util.*;

public class FileHandler {

    private static File resolve(String fileName) {
        String[] tries = { fileName, "data/" + fileName, "../" + fileName };
        for (String t : tries) {
            File f = new File(t);
            if (f.isFile()) return f;
        }
        return new File(fileName);
    }

    public static void write(String fileName, String data) {
        try {
            File file = resolve(fileName);
            if (!file.exists()) file.createNewFile();
            FileWriter fw = new FileWriter(file, true);
            fw.write(data + "\n");
            fw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void append(String fileName, String data) {
        write(fileName, data);
    }

    public static ArrayList<String> read(String fileName) {
        ArrayList<String> list = new ArrayList<>();
        File file = resolve(fileName);
        if (!file.exists()) return list;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String l = sc.nextLine();
                if (!l.trim().isEmpty()) list.add(l);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void writeAll(String fileName, ArrayList<String> data) {
        try {
            File file = resolve(fileName);
            FileWriter fw = new FileWriter(file, false);
            for (String line : data) fw.write(line + "\n");
            fw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
