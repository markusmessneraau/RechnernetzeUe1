package org.example.ue1;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TheRealThing extends Thread {
    private static float result = 0f;              // globales Ergebnis
    private static float[] sharedArray;            // von main einmal geladen

    private String filename;
    private int start;       // inklusiv
    private int end;         // exklusiv

    /**
     * Creates a new TheRealThing thread which operates
     * on the indexes start to end.
     */
    public TheRealThing(String filename, int start, int end) {
        this.filename = filename;
        this.start = start;
        this.end = end;
    }

    /**
     * Performs "eine komplizierte Berechnung" on array and
     * returns the result. (Hier: einfache Beispiel-Funktion)
     */
    public float eine_komplizierte_Berechnung(float[] array) {
        float acc = 0f;
        for (int i = start; i < end; i++) {
            float x = array[i];
            acc += x * x;
            acc += 0.5f * x + (float)Math.sin(x);
        }
        return acc;
    }

    @Override
    public void run() {
        float partial = eine_komplizierte_Berechnung(sharedArray);

        synchronized (TheRealThing.class) {
            result += partial;
        }
    }


    // Format: UTF-String, int ID, int count, dann count Floats
    private static float[] readArray(String pathToFile) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(pathToFile)))) {
            in.readUTF();
            in.readInt();
            int count = in.readInt();
            float[] data = new float[count];
            for (int i = 0; i < count; i++) data[i] = in.readFloat();
            return data;
        }
    }

    public static void main(String[] args) {
        String pathToFile = "./myArrayData.dat";
        int numThreads = 12;

        try {
            // 1 Array einmal laden
            sharedArray = readArray(pathToFile);
            int n = sharedArray.length;

            // 2 Arbeit auf Threads aufteilen (halb-offene Intervalle [start, end))
            int chunk = (n + numThreads - 1) / numThreads; // ceil(n / numThreads)
            List<Thread> threads = new ArrayList<>();

            for (int t = 0; t < numThreads; t++) {
                int start = t * chunk;
                if (start >= n) break;
                int end = Math.min(start + chunk, n);
                Thread th = new TheRealThing(pathToFile, start, end);
                threads.add(th);
                th.start();
            }

            // 3 Auf alle Threads warten
            for (Thread th : threads) th.join();

            // 4 Ergebnis ausgeben
            System.out.println("Array-Länge : " + n);
            System.out.println("Threads     : " + threads.size());
            System.out.println("Ergebnis    : " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}



