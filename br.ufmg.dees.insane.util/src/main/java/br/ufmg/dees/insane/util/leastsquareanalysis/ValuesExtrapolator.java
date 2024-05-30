package br.ufmg.dees.insane.util.leastsquareanalysis;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.MismatchedSizeException;

import java.util.ArrayList;

/**
 * Perform the least squares analysis to extrapolate values. Paper: Zienkiewicz,
 * O.C. and Zhu, J.Z. (1992), The superconvergent patch recovery and a
 * posteriori error estimates. Part 1: The recovery technique. International
 * Joutnal of Numeric Methods in Engineering Volume 33, Pages 1331-1364.
 * https://doi.org/10.1002/nme.1620330702
 */
public class ValuesExtrapolator {

  private int numberOfMonomials;

  public ValuesExtrapolator(int numberOfMonomials) {
    this.numberOfMonomials = numberOfMonomials;
  }

  /**
   * Recover the extrapolated double parameter through input values and points.
   * 
   * @param interestPoint The interest point where the double value will be
   *          recovered.
   * @param pointsToInterpolate Points with known values, to perform the
   *          interpolation.
   * @param values Values of "pointsToInterpolate". The line 'i' of the matrix
   *          corresponds to the property of point at position 'i'.
   * @return Extrapolated value.
   */
  public IMatrix recoverExtrapolatedValue(IPoint3d interestPoint, IPoint3d[] pointsToInterpolate, IMatrix[] values) {
    // Validating data entering
    validateInput(pointsToInterpolate, values);

    switch (pointsToInterpolate.length) {
      case 1:
        return values[0];

      case 2:
        return averageMatrix(values);

      default:
        return calculateExtrapolatedValue(interestPoint, pointsToInterpolate, values);
    }

  }

  /**
   * Validate if the sizes matches
   * 
   * @param pointsToInterpolate Array with points to interpolate.
   * @param values Array with matrix values.
   */
  private void validateInput(IPoint3d[] pointsToInterpolate, IMatrix[] values) {
    if (pointsToInterpolate.length != values.length) {
      throw (new MismatchedSizeException("The sizes of variables \"pointsToInterpolate\" and \"values\" don't match."));
    }
    int rows = values[0].getNumRow();
    int cols = values[0].getNumCol();
    for (int i = 0; i < values.length; i++) {
      if (values[i].getNumCol() != cols || values[i].getNumRow() != rows) {
        throw (new MismatchedSizeException("The sizes of matrices does not match."));
      }
    }
  }

  private IMatrix calculateExtrapolatedValue(IPoint3d interestPoint, IPoint3d[] pointsToInterpolate, IMatrix[] values) {
    IMatrix A = new IMatrix(this.numberOfMonomials, this.numberOfMonomials);
    A.setZero();
    for (IPoint3d point : pointsToInterpolate) {
      IMatrix p = this.getPolynomialP(point.getX(), point.getY());
      A.add(p.transpose3().mul2(p));
    }

    int cols = values[0].getNumCol();
    int rows = values[0].getNumRow();

    IMatrix b = new IMatrix(this.numberOfMonomials, cols * rows);
    b.setZero();
    for (int i = 0; i < pointsToInterpolate.length; i++) {
      IPoint3d point = pointsToInterpolate[i];
      IMatrix value = values[i].toVectorByRow().toMatrix().transpose3();
      IMatrix p = this.getPolynomialP(point.getX(), point.getY());
      b.add(p.transpose3().mul2(value));
    }
    IMatrix a = A.inverseJama().mul2(b);
    IMatrix p = this.getPolynomialP(interestPoint.getX(), interestPoint.getY());
    IMatrix pa = p.mul2(a);

    IMatrix ans = new IMatrix(rows, cols);
    int cont = 0;
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        ans.setElement(i, j, pa.getElement(0, cont));
        cont++;
      }
    }
    return ans;
  }

  private IMatrix averageMatrix(IMatrix[] matrices) {
    int nCols = matrices[0].getNumCol();
    int nRows = matrices[0].getNumRow();
    IMatrix average = new IMatrix(nRows, nCols);
    average.setZero();
    for (IMatrix matrix : matrices) {
      average.add(matrix);
    }
    average.scale(1 / matrices.length);
    return average;
  }

  /**
   * Returns a polynomial representing P.
   * 
   * @param xi x value
   * @param yi y value
   * @return a matrix with the monomials
   */
  private IMatrix getPolynomialP(double xi, double yi) {
    IMatrix p = new IMatrix(1, numberOfMonomials);
    int i = 1;
    int r = 0;
    int s = 0;
    int k = 1;

    while (i < numberOfMonomials) {
      for (int j = 1; j <= k; j++) {
        if (i <= numberOfMonomials) {
          r = k - j;
          s = j - 1;
          p.setElement(0, i - 1, Math.pow(xi, r) * Math.pow(yi, s));
          i++;
        }
      }
      k++;
    }
    return p;
  }

  /**
   * Return the number of monomials used in extrapolation
   * 
   * @return int Number of monomials
   */
  public int getNumberOfMonomials() {
    return numberOfMonomials;
  }

  /**
   * Sets the number of monomials used in extrapolation.
   * 
   * @param numberOfMonomials Number of monomials.
   */
  public void setNumberOfMonomials(int numberOfMonomials) {
    this.numberOfMonomials = numberOfMonomials;
  }

}
