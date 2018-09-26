package br.ufmg.dees.insane.util.linearalgebra;

import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

import java.io.Serializable;

public class DenseColtVector extends IVector implements Serializable, Cloneable {

  private static final long serialVersionUID = 1L;
  
  private DenseDoubleMatrix1D vector;

  public DenseColtVector(double[] vector) {
    super();
    this.vector = new DenseDoubleMatrix1D(vector);
  }
  
  public DenseColtVector(int length) {
    super();
    this.vector = new DenseDoubleMatrix1D(length);
  }
  
  public DenseColtVector(IVector vector) {
    super();
    this.vector = new DenseDoubleMatrix1D(vector.getVector());
  }
  
  private DenseDoubleMatrix1D getVectorColt() {
    return this.vector;
  }
  
  public double[] getVector() {
    return this.vector.elements();
  }
  
  /**
   * Retrieves the value at the specified index value of this vector.
   * 
   * @param index the index of the element to retrieve (zero indexed)
   * @return the value at the indexed element
   */
  public double getElement(int index) {
    return this.vector.get(index);
  }
  
  /**
   * Modifies the value at the specified index of this vector.
   * 
   * @param index the index if the element to modify (zero indexed)
   * @param value the new vector element value
   */
  public void setElement(int index, double value) {
    this.vector.set(index, value);
  }

  /**
   * Adds the value at the specified index of this vector.
   * 
   * @param index the index if the element to modify (zero indexed)
   * @param value to be added
   */
  public final void addElement(int index, double value) {
    this.vector.set(index, this.vector.get(index) + value);
  }
  
  
  
  /**
   * Sets the value of this vector to sum of itself and the specified vector.
   * 
   * @param vector the second vector
   */
  public void add(DenseColtVector vector) {
    this.vector.assign(vector.getVectorColt());
  }
  
  /**
   * Sets the value of this vector to the vector sum of vectors vector1 and
   * vector2.
   * 
   * @param vector1 the first vector
   * @param vector2 the second vector
   */
  public void add(DenseColtVector vector1, DenseColtVector vector2) {
    vector1.getVectorColt().checkSize(vector2.getVectorColt());
    
    for (int i = 0; i < (int) this.vector.size(); i++) {
      this.vector.set(i, vector1.getElement(i) + vector2.getElement(i));
    }
  }
  
}
