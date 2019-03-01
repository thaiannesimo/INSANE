package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;

public class SkylineLdlt extends Solver {

  @Override
  public IVector solveX() {
    
    /* local variables */
    int kn;
    int kl;
    int ku;
    int kh;
    int k;
    int ic;
    int klt;
    int ki;
    int nd;
    int kk;
    double b;
    double c;
    int modex = 3;

    /* Matrix factorization */
    int[] maxa = ((SkylineMatrix) this.a).getHeight();
    int nn = maxa.length - 1;
    double[] a = ((SkylineMatrix) this.a).getSkyline().getVector();
    double[] v = this.b.getVector();

    if (modex == 1 || modex == 3) {
      // this.write("\nA before factorization\n");
      for (int n = 0; n < nn; n++) {
        kn = maxa[n];
        kl = kn + 1;
        ku = maxa[n + 1] - 1;
        kh = ku - kl;

        if (kh > 0) {
          k = n - kh;
          ic = 0;
          klt = ku;

          for (int j = 0; j < kh; j++) {
            ic++;
            klt--;
            ki = maxa[k];
            nd = maxa[k + 1] - ki - 1;

            if (nd > 0) {
              /* minumum between ic and nd */
              if (ic > nd) {
                kk = nd;
              } else {
                kk = ic;
              }

              c = 0;
              for (int jj = 1; jj <= kk; jj++) {
                c += a[ki + jj] * a[klt + jj];
              }
              a[klt] -= c;
            } /* if */

            k++;
          } /* for j */

        } /* if */

        if (kh >= 0) {
          k = n;
          b = 0;

          for (int kj = kl; kj <= ku; kj++) {
            k--;
            ki = maxa[k];
            c = a[kj] / a[ki];
            b += c * a[kj];
            a[kj] = c;
          } /* for kj */

          a[kn] -= b;

        } /* if */

        if (a[kn] <= 0) {
          System.out.println("\n\n\nSTOP - STIFFNESS MATRIX NOT POSITIVE DEFINITE\n\n");
          System.out.printf("NON-POSITIVE PIVOT FOR EQUATION %4d\n", n);
          System.out.printf("PIVOT = %20.12f\n", a[kn]);
          // this.write("\nCuu\n");
          System.exit(1);
        } /* if */

      } /* for n */
    }

    /* RHS reduction */
    if (modex == 2 || modex == 3) {
      for (int n = 0; n < nn; n++) {
        kl = maxa[n] + 1;
        ku = maxa[n + 1] - 1;
        if ((ku - kl) >= 0) {
          k = n;
          c = 0;
          for (int kj = kl; kj <= ku; kj++) {
            k--;
            c += a[kj] * v[k];
          } /* for kj */

          v[n] -= c;
        } /* if */

      } /* for n */

      /* back-substitution */

      for (int n = 0; n < nn; n++) {
        k = maxa[n];
        v[n] /= a[k];
      } /* for */

      if (nn > 1) {
        int n = nn - 1;
        for (int jj = 1; jj < nn; jj++) {
          kl = maxa[n] + 1;
          ku = maxa[n + 1] - 1;

          if ((ku - kl) >= 0) {
            k = n;
            for (int kj = kl; kj <= ku; kj++) {
              k--;
              v[k] -= a[kj] * v[n];
            } /* for */

          } /* if */

          n--;

        } /* for jj */
      } /* if */
    }
    return new IVector(v);
  }

}
