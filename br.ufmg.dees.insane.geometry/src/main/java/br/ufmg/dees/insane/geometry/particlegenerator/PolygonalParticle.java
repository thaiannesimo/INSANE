package br.ufmg.dees.insane.geometry.particlegenerator;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;

import java.util.ArrayList;

  /**
   * This class represents an irregular particle.
   * 
   * @author Humberto Monteiro
   *
   */
  public class PolygonalParticle extends Particle {

    /** The particle shape (format). */
    private IPolygon shape;

    /** The default constructor. */
    public PolygonalParticle() {

    }

    /**
     * A constructor method for a irregular particle.
     * 
     * @param meanWidth The characteristic dimension of the particle (a width).
     */
    public PolygonalParticle(double meanWidth) {
      this.setCharacteristicDimension(meanWidth);
    }

    /**
     * A constructor method for a irregular particle.
     * 
     * @param polygon A polygon representing the shape of the particle.
     */
    public PolygonalParticle(IPolygon polygon) {
      this.setShape(polygon);
    }

    /**
     * A constructor method for a irregular particle.
     * 
     * @param points A set of polygon points representing the shape of the particle.
     */
    public PolygonalParticle(ArrayList<IPoint3d> points) {
      IPolygon polygon = new IPolygon(points);
      this.setShape(polygon);
    }

    /**
     * A constructor method for a irregular particle.
     * 
     * @param position The position of the particle center.
     * @param meanWidth The characteristic dimension of the particle.
     */
    public PolygonalParticle(IPoint3d position, double meanWidth) {
      this.setCharacteristicDimension(meanWidth);
      this.setPosition(position);
    }

    /**
     * A constructor method for a irregular particle.
     * 
     * @param position The position of the particle center.
     * @param points A set of polygon points representing the shape of the particle.
     * @param meanWidth The characteristic dimension of the particle.
     */
    public PolygonalParticle(IPoint3d position, ArrayList<IPoint3d> points, double meanWidth) {
      this.setCharacteristicDimension(meanWidth);
      this.setPosition(position);
      IPolygon polygon = new IPolygon(points);
      this.setShape(polygon);
    }

    @Override
    public double getVolume() {
      // TODO Auto-generated method stub
      return 0;
    }

    @Override
    public double getArea() {
      return this.shape.getArea();
    }

    @Override
    public Object getShape() {
      return (IPolygon) this.shape;
    }

    /**
     * Sets a polygon to the shape of this particle.
     * 
     * @param polygon A polygon representing the particle format.
     */
    public void setShape(IPolygon polygon) {
      this.shape = polygon;
    }

    @Override
    public ArrayList<IPoint3d> getDiscretizedShape(int numberDiv, boolean needExtraLayer, int controlParameter) {
      ArrayList<IPoint3d> discretizedShape = ((IPolygon) this.shape).getPointsList();
      discretizedShape.add(this.getPosition());
      return ((IPolygon) this.shape).getPointsList();
    }


}
