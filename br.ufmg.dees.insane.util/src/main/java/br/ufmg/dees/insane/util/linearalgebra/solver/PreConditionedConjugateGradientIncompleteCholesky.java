package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PreConditionedConjugateGradientIncompleteCholesky extends Solver {

  private final double  gradTol = 1e-12;
 
  @Override
  public IVector solveX() {
    
    this.x = new IVector(this.b);

    IMatrix m = new IMatrix(this.a.getNumCol(), this.a.getNumCol());
    m = this.a.incompleteCholeskyPreconditioner();

    int k = 0;
    IVector x1 = new IVector(this.b.getSize());
    IVector r = new IVector(this.b.getSize());
    IVector r1 = new IVector(this.b.getSize());
    IVector r2 = new IVector(this.b.getSize());
    IVector z1 = new IVector(this.b.getSize());
    IVector z2 = new IVector(this.b.getSize());
    
    double alpha = 0;
    double beta = 0;
    r = (IVector) this.b.clone();
    IVector p = new IVector(this.b.getSize());
    IVector p1 = new IVector(this.b.getSize());
    r2 = (IVector) r.clone();

    m.inverse();

    IVector z0 = new IVector(this.b.getSize());
    z0 = m.mul(r);

   
    while (!r.isZero(gradTol)) {

      z1 = m.mul(r);

      k += 1;
      if (k == 1) {
        p = (IVector) z0.clone();
        r1 = (IVector) r.clone();
      } else {
        beta = (r1.dot(z1) / r2.dot(z2));
        p = new IVector(this.b.getSize());
        p.add(z1, p1.scaleVector(beta));
      }
      alpha = r1.dot(z1) / p.dot(this.a.mul(p));
      this.x.add(x1, p.scaleVector(alpha));
      r.sub(r1, this.a.mul(p).scaleVector(alpha));

      x1 = (IVector) this.x.clone();
      r2 = (IVector) r1.clone();
      r1 = (IVector) r.clone();
      p1 = (IVector) p.clone();
      z2 = (IVector) z1.clone();
    }

    return this.x;
  }

}

