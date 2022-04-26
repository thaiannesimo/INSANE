package br.ufmg.dees.insane.geometry.particlegenerator;

import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * This class represents a spherical particle.
 * 
 * @author Humberto Monteiro
 *
 */
public class CircularParticle extends Particle {
  
  /**
   * Creates a circular particle.
   * @param center The center of the circular particle.
   * @param radius The radius of the circular particle.
   */
  public CircularParticle(IPoint3d center, double radius){
    this.setPosition(center);
    this.setCharacteristicDimension(radius);
  }
  
  /**
   * Creates a circular particle.
   * @param characteristicDimension The radius of the circular particle.
   */
  public CircularParticle(double radius){
    this.setCharacteristicDimension(radius);
  }

  @Override
  public double getArea() {
    return Math.PI * this.getCharacteristicDimension() * this.getCharacteristicDimension();
  }

  @Override
  public Circle getShape() {
    Circle circle = new Circle(this.getPosition(), this.getCharacteristicDimension());
    return circle;
  }

  @Override
  public double getVolume() {
    // Can't calculate the volume of a surface.
    new UnsupportedOperationException();
    return 0;
  }

  @Override
  public ArrayList<IPoint3d> getDiscretizedShape(int numberDiv, boolean needExtraLayer, int controlParameter) {
 // Getting 'numberDiv' points on the particle boundary
    ArrayList<IPoint3d> discretizedShape = ((Circle) this.getShape()).divideCircle(numberDiv);
    // Adding the center point
    discretizedShape.add(this.getPosition());
    // If a extra layer of (internal) points is needed
    if (needExtraLayer) {
      double increment = ((double) controlParameter / (double) numberDiv) * this.getCharacteristicDimension();
      int numLayers = (int) Math.round(this.getCharacteristicDimension() / increment);
      double auxRadius = 0.0;
      // Creating extra layers; the number of points is proportional to 4
      // (1st layer = 4 pts; 2nd layer = 8; etc.)
      for (int i = 0; i < numLayers - 1; i++) {
        auxRadius += increment;
        Circle auxCircle = new Circle(this.getPosition(), auxRadius);
        // ArrayList<IPoint3d> additionalLayer = auxCircle.divideCircle(controlParameter * (i + 1));
        ArrayList<IPoint3d> additionalLayer = auxCircle.divideCircle(4 * (i + 1));
        discretizedShape.addAll(additionalLayer);
      }
    }
    return discretizedShape;
  }


}
