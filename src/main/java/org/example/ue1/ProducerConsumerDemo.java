package org.example.ue1;

import java.util.Random;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicBoolean;


//mit chatGPT 5 gelöst
public class ProducerConsumerDemo {
    public static void main(String[] args) throws InterruptedException {
        Stack<Integer> sharedStack = new Stack<>();
        AtomicBoolean done = new AtomicBoolean(false);

        Thread producer = new Producer(sharedStack, done);
        Thread consumer = new Consumer(sharedStack, done);

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();
    }
}

class Producer extends Thread {
    private final Stack<Integer> stack;
    private final AtomicBoolean done;
    private final Random rnd = new Random();

    public Producer(Stack<Integer> stack, AtomicBoolean done) {
        this.stack = stack;
        this.done = done;
    }

    @Override
    public void run() {
        for (int i = 0; i < 1000; i++) {
            int value = rnd.nextInt(100);
            synchronized (stack) {
                stack.push(value);
                stack.notifyAll(); // weckt den Consumer
            }
        }
        done.set(true);
        synchronized (stack) {
            stack.notifyAll(); // falls Consumer noch wartet
        }
    }
}

class Consumer extends Thread {
    private final Stack<Integer> stack;
    private final AtomicBoolean done;
    private final Random rnd = new Random();

    public Consumer(Stack<Integer> stack, AtomicBoolean done) {
        this.stack = stack;
        this.done = done;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int sum = 0;
                int take;

                synchronized (stack) {
                    while (stack.isEmpty() && !done.get()) {
                        stack.wait(); // warten bis Producer etwas einfügt
                    }
                    if (stack.isEmpty() && done.get()) {
                        break; // fertig, nichts mehr da
                    }
                    int n = stack.size();
                    take = 1 + rnd.nextInt(n); // zufällig 1..n Elemente nehmen
                    for (int i = 0; i < take; i++) {
                        sum += stack.pop();
                    }
                }

                System.out.println("Consumer took " + take + " values, sum=" + sum);
                Thread.sleep(10); // kleine Pause
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
