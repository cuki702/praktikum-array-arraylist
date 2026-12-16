import java.util.Arrays;

public class ArrayOperations {
    // Menelusuri array dan mengembalikan isinya sebagai teks.
    public static String traversal(int[] values) {
        return Arrays.toString(values);
    }

    // Mengembalikan indeks kemunculan pertama atau -1 jika nilai tidak ditemukan.
    public static int linearSearch(int[] values, int target) {
        for (int index = 0; index < values.length; index++) {
            if (values[index] == target) {
                return index;
            }
        }
        return -1;
    }

    // Mencari nilai pada array yang sudah terurut naik. Hasilnya -1 jika tidak ditemukan.
    public static int binarySearch(int[] values, int target) {
        int left = 0;
        int right = values.length - 1;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            if (values[middle] == target) {
                return middle;
            }
            if (values[middle] < target) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return -1;
    }

    // Menyisipkan nilai pada indeks tujuan dan mengembalikan array baru.
    public static int[] insert(int[] values, int index, int value) {
        if (index < 0 || index > values.length) {
            throw new IndexOutOfBoundsException("Indeks penyisipan: " + index);
        }

        int[] result = new int[values.length + 1];
        System.arraycopy(values, 0, result, 0, index);
        result[index] = value;
        System.arraycopy(values, index, result, index + 1, values.length - index);
        return result;
    }

    // Menghapus elemen pada indeks tujuan dan mengembalikan array baru.
    public static int[] delete(int[] values, int index) {
        if (index < 0 || index >= values.length) {
            throw new IndexOutOfBoundsException("Indeks penghapusan: " + index);
        }

        int[] result = new int[values.length - 1];
        System.arraycopy(values, 0, result, 0, index);
        System.arraycopy(values, index + 1, result, index, values.length - index - 1);
        return result;
    }

    // Mengurutkan array secara langsung dari nilai terkecil ke terbesar.
    public static void sort(int[] values) {
        Arrays.sort(values);
    }
}
