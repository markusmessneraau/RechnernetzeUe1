package org.example.ue1;

import java.util.Arrays;

//mit chatGPT 5 gelöst

public class IntegerList {
    protected int[] data;
    protected int size;
    private static final int DEFAULT_SIZE = 10;

    // Standard-Konstruktor
    public IntegerList() {
        data = new int[DEFAULT_SIZE];
    }

    // Copy-Konstruktor
    public IntegerList(IntegerList toCopy) {
        synchronized (toCopy) {
            this.size = toCopy.size;
            this.data = Arrays.copyOf(toCopy.data, toCopy.size);
        }
    }

    //wert an der stelle i zurückgeben
    public synchronized int get(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException();
        return data[index];
    }

    //einen wert hinzufügen, wenn kein platz, array vergrößern
    public synchronized void add(int value) {
        if (size == data.length)
            setCapacity(Math.max(1, data.length * 2)); // vergrößern bei Bedarf
        data[size++] = value;
    }

    //alle einträge löschen
    public synchronized void clear() {
        size = 0; // Array bleibt, nur Größe zurücksetzen
    }

    // neue kapazität
    public synchronized void setCapacity(int n) {
        if (n < 0)
            throw new IllegalArgumentException("capacity < 0");
        int[] newData = new int[n];
        System.arraycopy(data, 0, newData, 0, Math.min(size, n));
        data = newData;
        size = Math.min(size, n); // falls verkleinert wurde
    }

    //toArray()  kopie des arrays
    public synchronized int[] toArray() {
        return Arrays.copyOf(data, size);
    }


    public synchronized int size() {
        return size;
    }

    // Test mit mehreren Threads
    public static void main(String[] args) throws InterruptedException {
        IntegerList list = new IntegerList();

        Runnable writer = () -> {
            for (int i = 0; i < 100_000; i++) list.add(i);
        };

        Runnable reader = () -> {
            for (int i = 0; i < 100_000; i++) {
                int s = list.size();
                if (s > 0) list.get((int)(Math.random() * s));
                list.toArray();
            }
        };

        Thread w1 = new Thread(writer), w2 = new Thread(writer);
        Thread r1 = new Thread(reader), r2 = new Thread(reader);

        w1.start(); w2.start(); r1.start(); r2.start();
        w1.join();  w2.join();  r1.join();  r2.join();

        System.out.println("Final size: " + list.size());
    }
}
