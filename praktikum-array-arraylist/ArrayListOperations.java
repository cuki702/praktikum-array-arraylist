import java.util.ArrayList;
import java.util.Collections;

public class ArrayListOperations {
    // Menelusuri ArrayList dan mengembalikan isinya sebagai teks.
    public static String traversal(ArrayList<Integer> values) {
        return values.toString();
    }

    // Menambahkan nilai di akhir ArrayList.
    public static void add(ArrayList<Integer> values, int value) {
        values.add(value);
    }

    // Menyisipkan nilai pada indeks tujuan.
    public static void insert(ArrayList<Integer> values, int index, int value) {
        values.add(index, value);
    }

    // Menghapus elemen pada indeks tujuan.
    public static void delete(ArrayList<Integer> values, int index) {
        values.remove(index);
    }

    // Mengembalikan indeks kemunculan pertama atau -1 jika nilai tidak ditemukan.
    public static int linearSearch(ArrayList<Integer> values, int target) {
        return values.indexOf(target);
    }

    // Mencari nilai pada ArrayList yang sudah terurut naik. Hasilnya -1 jika tidak ditemukan.
    public static int binarySearch(ArrayList<Integer> values, int target) {
        int index = Collections.binarySearch(values, target);
        return index < 0 ? -1 : index;
    }

    // Mengurutkan ArrayList secara langsung dari nilai terkecil ke terbesar.
    public static void sort(ArrayList<Integer> values) {
        Collections.sort(values);
    }
}
