public class SortTask {

    public static void quickSort(int[] arr, int low, int high, Window win, int delayMs)
            throws InterruptedException {
        if (low < high) {
            int p = partition(arr, low, high, win, delayMs);
            quickSort(arr, low, p - 1, win, delayMs);
            quickSort(arr, p + 1, high, win, delayMs);
        }
    }

    private static int partition(int[] arr, int low, int high, Window win, int delayMs)
            throws InterruptedException {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
                win.step(arr, delayMs);
            }
        }
        int tmp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = tmp;
        win.step(arr, delayMs);
        return i + 1;
    }

    public static void mergeSort(int[] arr, int left, int right, Window win, int delayMs)
            throws InterruptedException {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, left, mid, win, delayMs);
            mergeSort(arr, mid + 1, right, win, delayMs);
            merge(arr, left, mid, right, win, delayMs);
        }
    }

    private static void merge(int[] arr, int left, int mid, int right, Window win, int delayMs)
            throws InterruptedException {
        int[] temp = new int[right - left + 1];
        int i = left;
        int j = mid + 1;
        int k = 0;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
        }
        while (i <= mid) {
            temp[k++] = arr[i++];
        }
        while (j <= right) {
            temp[k++] = arr[j++];
        }

        for (int idx = 0; idx < temp.length; idx++) {
            arr[left + idx] = temp[idx];
            win.step(arr, delayMs);
        }
    }

    public static void insertionSort(int[] arr, Window win, int delayMs)
            throws InterruptedException {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
                win.step(arr, delayMs);
            }
            arr[j + 1] = key;
            win.step(arr, delayMs);
        }
    }
}