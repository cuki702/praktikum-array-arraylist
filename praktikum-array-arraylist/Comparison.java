import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;

public class Comparison {
    private static final int WARMUP_RUNS = 60;
    private static final int MEASURED_RUNS = 101;

    // Menyimpan hasil agar JVM tetap memperlakukan hasil operasi sebagai data yang digunakan.
    private static volatile Object lastResult;

    public static void main(String[] args) {
        showExamples();

        System.out.println("\nPerbandingan waktu eksekusi (median dalam nanodetik)");
        System.out.printf("%6s  %-24s  %12s  %14s%n", "Elemen", "Operasi", "Array (ns)", "ArrayList (ns)");
        for (int size : new int[] {100, 1_000, 10_000}) {
            compareOperations(size);
        }

        System.out.println("\nSetiap angka adalah median dari " + MEASURED_RUNS
                + " pengukuran setelah " + WARMUP_RUNS + " pemanasan.");
        System.out.println("Traversal mencakup pembuatan teks. Pencetakan dilakukan di luar pengukuran.");
        System.out.println("Penyisipan dan penambahan pada ArrayList diuji dengan satu slot cadangan.");
        System.out.println("Array int menyimpan nilai primitif. ArrayList<Integer> menyimpan referensi ke Integer.");
    }

    // Menampilkan contoh hasil setiap operasi dengan data yang mudah diperiksa.
    private static void showExamples() {
        int[] array = {10, 20, 30, 40, 50};
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(10, 20, 30, 40, 50));

        System.out.println("Array Traversal: " + ArrayOperations.traversal(array));
        System.out.println("ArrayList Traversal: " + ArrayListOperations.traversal(list));
        System.out.println("Linear search 30 pada Array: indeks " + ArrayOperations.linearSearch(array, 30));
        System.out.println("Linear search 30 pada ArrayList: indeks " + ArrayListOperations.linearSearch(list, 30));
        System.out.println("Binary search 30 pada Array: indeks " + ArrayOperations.binarySearch(array, 30));
        System.out.println("Binary search 30 pada ArrayList: indeks " + ArrayListOperations.binarySearch(list, 30));

        array = ArrayOperations.insert(array, 2, 25);
        ArrayListOperations.insert(list, 2, 25);
        System.out.println("Array setelah penyisipan 25: " + ArrayOperations.traversal(array));
        System.out.println("ArrayList setelah penyisipan 25: " + ArrayListOperations.traversal(list));

        array = ArrayOperations.delete(array, 2);
        ArrayListOperations.delete(list, 2);
        System.out.println("Array setelah penghapusan 25: " + ArrayOperations.traversal(array));
        System.out.println("ArrayList setelah penghapusan 25: " + ArrayListOperations.traversal(list));

        array = ArrayOperations.insert(array, array.length, 15);
        ArrayListOperations.add(list, 15);
        System.out.println("Array setelah penambahan 15: " + ArrayOperations.traversal(array));
        System.out.println("ArrayList setelah penambahan 15: " + ArrayListOperations.traversal(list));

        ArrayOperations.sort(array);
        ArrayListOperations.sort(list);
        System.out.println("Array setelah pengurutan: " + ArrayOperations.traversal(array));
        System.out.println("ArrayList setelah pengurutan: " + ArrayListOperations.traversal(list));
    }

    // Membandingkan operasi yang sama dengan isi data dan posisi yang sama.
    private static void compareOperations(int size) {
        int[] sortedArray = new int[size];
        ArrayList<Integer> sortedList = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            int value = index * 2;
            sortedArray[index] = value;
            sortedList.add(value);
        }

        ArrayList<Integer> shuffledList = new ArrayList<>(sortedList);
        Collections.shuffle(shuffledList, new Random(42));
        int[] shuffledArray = new int[size];
        for (int index = 0; index < size; index++) {
            shuffledArray[index] = shuffledList.get(index);
        }

        int target = sortedArray[size * 3 / 4];
        int middle = size / 2;
        Supplier<ArrayList<Integer>> listWithSpareSlot = () -> {
            ArrayList<Integer> copy = new ArrayList<>(size + 1);
            copy.addAll(sortedList);
            return copy;
        };

        printRow(size, "Traversal",
                measure(() -> sortedArray, ArrayOperations::traversal),
                measure(() -> sortedList, ArrayListOperations::traversal));
        printRow(size, "Linear search",
                measure(() -> sortedArray, data -> ArrayOperations.linearSearch(data, target)),
                measure(() -> sortedList, data -> ArrayListOperations.linearSearch(data, target)));
        printRow(size, "Binary search",
                measure(() -> sortedArray, data -> ArrayOperations.binarySearch(data, target)),
                measure(() -> sortedList, data -> ArrayListOperations.binarySearch(data, target)));
        printRow(size, "Penyisipan di tengah",
                measure(() -> sortedArray, data -> ArrayOperations.insert(data, middle, -1)),
                measure(listWithSpareSlot, data -> {
                    ArrayListOperations.insert(data, middle, -1);
                    return data;
                }));
        printRow(size, "Penghapusan di tengah",
                measure(() -> sortedArray, data -> ArrayOperations.delete(data, middle)),
                measure(() -> new ArrayList<>(sortedList), data -> {
                    ArrayListOperations.delete(data, middle);
                    return data;
                }));
        printRow(size, "Penambahan di akhir",
                measure(() -> sortedArray, data -> ArrayOperations.insert(data, size, -1)),
                measure(listWithSpareSlot, data -> {
                    ArrayListOperations.add(data, -1);
                    return data;
                }));
        printRow(size, "Pengurutan",
                measure(shuffledArray::clone, data -> {
                    ArrayOperations.sort(data);
                    return data;
                }),
                measure(() -> new ArrayList<>(shuffledList), data -> {
                    ArrayListOperations.sort(data);
                    return data;
                }));
    }

    // Mengembalikan median waktu operasi. Penyiapan data dilakukan sebelum timer dimulai.
    private static <T> long measure(Supplier<T> prepare, Function<T, ?> operation) {
        for (int run = 0; run < WARMUP_RUNS; run++) {
            lastResult = operation.apply(prepare.get());
        }

        long[] durations = new long[MEASURED_RUNS];
        for (int run = 0; run < durations.length; run++) {
            T data = prepare.get();
            long start = System.nanoTime();
            Object result = operation.apply(data);
            durations[run] = System.nanoTime() - start;
            lastResult = result;
        }

        Arrays.sort(durations);
        return durations[durations.length / 2];
    }

    // Menulis satu baris pada tabel perbandingan.
    private static void printRow(int size, String name, long arrayTime, long listTime) {
        System.out.printf(Locale.ROOT, "%6d  %-24s  %12d  %14d%n", size, name, arrayTime, listTime);
    }
}
