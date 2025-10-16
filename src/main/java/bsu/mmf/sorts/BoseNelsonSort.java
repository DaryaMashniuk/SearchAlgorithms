package bsu.mmf.sorts;

public class BoseNelsonSort {

  public static int[] sort(int[] array) {
      int n = array.length;
      int m = 1;
      while(m < n) {
        int j = 0;
        while (j + m < n) {
          merge(array,j,m,m,n);
          j = j+2*m;
        }
        m = 2*m;
      }
      return array;
  }

  public static void merge(int[] array, int start, int blockSize, int dist, int n) {
      if (start + dist < n) {
        if (blockSize == 1) {
          compareAndSwap(array, start, start + dist);
        } else {
          blockSize = blockSize / 2;

          merge(array, start, blockSize, dist, n);

          if (start + dist+ blockSize < n) {
            merge(array, start + blockSize, blockSize, dist, n);
          }

          merge(array, start + blockSize, blockSize, dist-blockSize, n);
        }
      }

  }

  public static void compareAndSwap(int[] a, int i, int j) {
    if (a[i] > a[j]) {
      int tmp = a[i];
      a[i] = a[j];
      a[j] = tmp;
    }
  }
}
