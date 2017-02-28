/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing a circular quadrature domain.
 * 
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class CircularQuadratureDomain extends QuadratureDomain {

  /**
   * The radius of this circular quadrature domain.
   */
  private double radius;
  
  /**
   * The center of this circular quadrature domain.
   */
  private IPoint3d center;
  
  /**
   * Returns the radius of this circular quadrature domain.
   * @return the radius of this circular quadrature domain
   */
  public double getRadius() {
    return radius;
  }

  /**
   * Set the radius of this circular quadrature domain.
   * @param radius the radius to set
   */
  public void setRadius(double radius) {
    this.radius = radius;
  }

  /**
   * Returns the center of this circular quadrature domain.
   * @return the center of this circular quadrature domain
   */
  public IPoint3d getCenter() {
    return center;
  }

  /**
   * Set the center of this circular quadrature domain.
   * @param center the center to set
   */
  public void setCenter(IPoint3d center) {
    this.center = center;
  }

  /**
   * 
   */
  public CircularQuadratureDomain() {
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain#addDegeneration(br.ufmg.dees.insane.materialmedia.degeneration.Degeneration)
   */
  @Override
  public void addDegeneration(Degeneration dg) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain#initDegenerations()
   */
  @Override
  public void initDegenerations() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain#getJacobianTransformation()
   */
  @Override
  public double getJacobianTransformation() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain#getTransformationMatrix()
   */
  @Override
  public IMatrix getTransformationMatrix() {
    // TODO Auto-generated method stub
    return null;
  }

}
