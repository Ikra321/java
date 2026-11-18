import java.util.Arrays;
import java.util.Random;
import javax.swing.SwingUtilities;

public class Main {

    private static final int COUNT = 60;
    private static final int DELAY_MS = 25;

    public static void main(String[] args) {
        int[] baseData = generateData(COUNT, 10, 500);
        int maxValue = Arrays.stream(baseData).max().orElse(1);

        SwingUtilities.invokeLater(() -> {
            Window quickWin = new Window("QuickSort", 50, 80, maxValue);
            Window mergeWin = new Window("Merge Sort", 480, 80, maxValue);
            Window insertWin = new Window("Insertion Sort", 910, 80, maxValue);

            quickWin.setVisible(true);
            mergeWin.setVisible(true);
            insertWin.setVisible(true);

            SortRunner.start(
                    "QuickSort",
                    Arrays.copyOf(baseData, baseData.length),
                    quickWin,
                    arr -> SortTask.quickSort(arr, 0, arr.length - 1, quickWin, DELAY_MS)
            );

            SortRunner.start(
                    "Merge Sort",
                    Arrays.copyOf(baseData, baseData.length),
                    mergeWin,
                    arr -> SortTask.mergeSort(arr, 0, arr.length - 1, mergeWin, DELAY_MS)
            );

            SortRunner.start(
                    "Insertion Sort",
                    Arrays.copyOf(baseData, baseData.length),
                    insertWin,
                    arr -> SortTask.insertionSort(arr, insertWin, DELAY_MS)
            );
        });
    }

    private static int[] generateData(int size, int min, int max) {
        Random rnd = new Random(42);
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = min + rnd.nextInt(max - min + 1);
        }
        return arr;
    }
}