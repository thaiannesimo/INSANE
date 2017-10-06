package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MaterialTemp;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ListIterator;

public class FemModelTemp extends FemModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femModel.FemModel#init()
   */
  public void init() {
    // Initialize the model
    super.init();
    this.setMaterialTemp();

    // double temperature;
    //
    // //Iterate trough all the elements to redefine the materials in the
    // degenerations.
    // ListIterator<Element> j = this.getElementsList().listIterator();
    //
    // //String leftAlignFormat = "| %-15s | %-8s | %-10f | %-10f | %-10f |
    // %-10f | %-10f | %-10f | %-10f | %-10f | %-10f |%n";
    // //System.out.format("| Element | Degeneration | x value | y value |
    // Temperature | E0 | Poisson | LC | gf | Fc | Ft | ec | Bth |%n");
    //
    // while (j.hasNext()) {
    // Element elem = j.next();
    // //Cartesian coordinates of the element's nodes.
    // IMatrix cartesianNodalCoordsMatrix =
    // elem.getLocalCartesianNodalCoordsMatrix();
    // //Nodal temperatures
    // IVector nodalTemperatures = elem.getNodalScalarValues();
    // Shape shape = elem.getShape();
    // //Element's degenerations
    // ListIterator<Degeneration> dgs = elem.getDegenerations().listIterator();
    // while (dgs.hasNext()) {
    // Degeneration dgn = dgs.next();
    // //Material mat = Material.createInstance("FMBMCarreiraIngraffea");
    // Material mat = Material.createInstance("FMBMCarreira");
    // //Natural coordinates of the Gauss Points, necessary to calculate the
    // cartesian coordinates
    // double[] coords = dgn.getRepresentation().getNaturalcoords().toDouble();
    // //Cartesian coordinates of the Gauss Points
    // IVector v = elem.getCartesianPointCoords(coords);
    // //Degeneration's temperature
    // //temperature =
    // closerTemperature(cartesianNodalCoordsMatrix,v,nodalTemperatures);
    // temperature =
    // bilinearInterpolation(cartesianNodalCoordsMatrix,v,nodalTemperatures);
    //
    // /*
    // temperature = 0;
    // if(v.getElement(0)<0.25){
    // temperature = 1250.0;
    // }
    // else if(v.getElement(0)>0.25 && v.getElement(0)<0.5){
    // temperature = 1000.0;
    // }
    // else if(v.getElement(0)>0.5 && v.getElement(0)<0.75){
    // temperature = 750.0;
    // }
    // else if(v.getElement(0)>0.75){
    // temperature = 500.0;
    // }
    // */
    //
    //
    // if(temperature <= 1250 && temperature > 1125){
    // temperature = 1250.0;
    // }
    // else if(temperature <= 1125 && temperature > 875){
    // temperature = 1000.0;
    // }
    // else if(temperature <= 875 && temperature > 625){
    // temperature = 750.0;
    // }
    // else if(temperature <= 625){
    // temperature = 500.0;
    // }
    //
    // /*
    // if(temperature <= 1250 && temperature > 1000){
    // temperature = 1250.0;
    // }
    // else if(temperature <= 1000 && temperature > 750){
    // temperature = 1000.0;
    // }
    // else if(temperature <= 750 && temperature > 500){
    // temperature = 750.0;
    // }
    // else if(temperature <= 500){
    // temperature = 500.0;
    // }
    // */
    //
    // //mat = dgn.getMaterial().getTempDependentMaterials(temperature);
    //
    // mat = dgn.getMaterial().interpolateMaterial(temperature);
    //
    // dgn.setMaterial(mat);
    //
    // /*
    // System.out.format(leftAlignFormat, elem.getLabel(),
    // dgn.getLabel(),v.getElement(0),v.getElement(1),
    // temperature,mat.getMaterialValues(Concrete.E0),
    // mat.getMaterialValues(Material.POISSON),
    // + mat.getMaterialValues(FractureMechanicsBasedMaterials.H),
    // mat.getMaterialValues(Concrete.GF),
    // + mat.getMaterialValues(Concrete.F_C),
    // mat.getMaterialValues(Concrete.F_T), mat.getMaterialValues(Concrete.E_C),
    // + mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH));
    // */
    // }
    // }
  }

  public void setMaterialTemp() {
    double temperature;

    // Iterate trough all the elements to redefine the materials in the
    // degenerations.
    ListIterator<Element> j = this.getElementsList().listIterator();

    // String leftAlignFormat = "| %-15s | %-8s | %-10f | %-10f | %-10f | %-10f
    // | %-10f | %-10f | %-10f | %-10f | %-10f |%n";
    // System.out.format("| Element | Degeneration | x value | y value |
    // Temperature | E0 | Poisson | LC | gf | Fc | Ft | ec | Bth |%n");

    while (j.hasNext()) {
      Element elem = j.next();
      // Cartesian coordinates of the element's nodes.
      IMatrix cartesianNodalCoordsMatrix = elem.getLocalCartesianNodalCoordsMatrix();
      // Nodal temperatures
      IVector nodalTemperatures = this.getNodalScalarValues(elem);
      Shape shape = elem.getShape();
      // Element's degenerations
      ListIterator<Degeneration> dgs = elem.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dgn = dgs.next();
        Material mat = Material.createInstance("FmbmCarreiraIngraffea");
       // Material mat = Material.createInstance("FmbmCarreira");
        // Natural coordinates of the Gauss Points, necessary to calculate the
        // cartesian coordinates
        double[] coords = dgn.getRepresentation().getNaturalcoords().toDouble();
        // Cartesian coordinates of the Gauss Points
        IVector v = elem.getCartesianPointCoords(coords);
        // Degeneration's temperature
        // temperature =
        // closerTemperature(cartesianNodalCoordsMatrix,v,nodalTemperatures);
        temperature = bilinearInterpolation(cartesianNodalCoordsMatrix, v, nodalTemperatures);

        /*
         * temperature = 0; if(v.getElement(0)<0.25){ temperature = 1250.0; }
         * else if(v.getElement(0)>0.25 && v.getElement(0)<0.5){ temperature =
         * 1000.0; } else if(v.getElement(0)>0.5 && v.getElement(0)<0.75){
         * temperature = 750.0; } else if(v.getElement(0)>0.75){ temperature =
         * 500.0; }
         */

        /*
         * if(temperature <= 1250 && temperature > 1125){ temperature = 1250.0;
         * } else if(temperature <= 1125 && temperature > 875){ temperature =
         * 1000.0; } else if(temperature <= 875 && temperature > 625){
         * temperature = 750.0; } else if(temperature <= 625){ temperature =
         * 500.0; }
         */

        /*
         * if(temperature <= 1600 && temperature > 1125){ temperature = 1250.0;
         * } else if(temperature <= 1125 && temperature > 875){ temperature =
         * 1000.0; } else if(temperature <= 875 && temperature > 625){
         * temperature = 750.0; } else if(temperature <= 625){ temperature =
         * 500.0; }
         */

        // mat = dgn.getMaterial().getTempDependentMaterials(temperature);

        mat = ((MaterialTemp) dgn.getMaterial()).interpolateMaterial(temperature);

        dgn.setMaterial(mat);

        /*
         * System.out.format(leftAlignFormat, elem.getLabel(),
         * dgn.getLabel(),v.getElement(0),v.getElement(1),
         * temperature,mat.getMaterialValues(Concrete.E0),
         * mat.getMaterialValues(Material.POISSON), +
         * mat.getMaterialValues(FractureMechanicsBasedMaterials.H),
         * mat.getMaterialValues(Concrete.GF), +
         * mat.getMaterialValues(Concrete.F_C),
         * mat.getMaterialValues(Concrete.F_T),
         * mat.getMaterialValues(Concrete.E_C), +
         * mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH));
         */
      }
    }
  }

  public double closerTemperature(IMatrix cartesianNodalCoords, IVector cartesianGaussCoords, IVector Temperatures) {

    double temperature = 0;
    double distance = 1e10;

    for (int i = 0; i < cartesianNodalCoords.getNumRow(); i++) {
      double pointsDistance;
      pointsDistance = Math
          .sqrt(Math.pow(cartesianNodalCoords.getElement(i, 0) - cartesianGaussCoords.getElement(0), 2) + Math.pow(cartesianNodalCoords.getElement(i, 1) - cartesianGaussCoords.getElement(1), 2));

      if (pointsDistance < distance) {
        temperature = Temperatures.getElement(i);
        distance = pointsDistance;
      }

    }

    return temperature;

  }

  public double bilinearInterpolation(IMatrix cartesianNodalCoords, IVector cartesianGaussCoords, IVector nodalTemperatures) {

    double PGtemperature = 0;

    double x1 = cartesianNodalCoords.getElement(0, 0);
    double x2 = cartesianNodalCoords.getElement(0, 0);
    double y1 = cartesianNodalCoords.getElement(0, 1);
    double y2 = cartesianNodalCoords.getElement(0, 1);

    double fQ11 = 0;
    double fQ21 = 0;
    double fQ12 = 0;
    double fQ22 = 0;

    double A;

    for (int i = 0; i < cartesianNodalCoords.getNumRow(); i++) {
      if (cartesianNodalCoords.getElement(i, 0) < x1) {
        x1 = cartesianNodalCoords.getElement(i, 0);
      }

      if (cartesianNodalCoords.getElement(i, 0) > x2) {
        x2 = cartesianNodalCoords.getElement(i, 0);
      }

      if (cartesianNodalCoords.getElement(i, 1) < y1) {
        y1 = cartesianNodalCoords.getElement(i, 1);
      }

      if (cartesianNodalCoords.getElement(i, 1) > y2) {
        y2 = cartesianNodalCoords.getElement(i, 1);
      }
    }

    A = (x2 - x1) * (y2 - y1);

    for (int i = 0; i < cartesianNodalCoords.getNumRow(); i++) {

      if (cartesianNodalCoords.getElement(i, 0) == x1 && cartesianNodalCoords.getElement(i, 1) == y1) {
        fQ11 = nodalTemperatures.getElement(i);
      }

      if (cartesianNodalCoords.getElement(i, 0) == x2 && cartesianNodalCoords.getElement(i, 1) == y1) {
        fQ21 = nodalTemperatures.getElement(i);
      }

      if (cartesianNodalCoords.getElement(i, 0) == x1 && cartesianNodalCoords.getElement(i, 1) == y2) {
        fQ12 = nodalTemperatures.getElement(i);
      }

      if (cartesianNodalCoords.getElement(i, 0) == x2 && cartesianNodalCoords.getElement(i, 1) == y2) {
        fQ22 = nodalTemperatures.getElement(i);
      }

      PGtemperature = fQ11 / A * (x2 - cartesianGaussCoords.getElement(0)) * (y2 - cartesianGaussCoords.getElement(1));
      PGtemperature = PGtemperature + fQ21 / A * (cartesianGaussCoords.getElement(0) - x1) * (y2 - cartesianGaussCoords.getElement(1));
      PGtemperature = PGtemperature + fQ12 / A * (x2 - cartesianGaussCoords.getElement(0)) * (cartesianGaussCoords.getElement(1) - y1);
      PGtemperature = PGtemperature + fQ22 / A * (cartesianGaussCoords.getElement(0) - x1) * (cartesianGaussCoords.getElement(1) - y1);

    }

    return PGtemperature;
  }

  public IVector getNodalScalarValues(Element e) {
    IVector nodalTemperatures = new IVector(e.getIncidence().size());
    ListIterator<ElementNode> nds = e.getIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      ElementNode node = nds.next();
      for (int i = 0; i < e.getAnalysisModel().getGeometricDominion(); i++) {
        nodalTemperatures.setElement((position), (Double) node.getNode().getNodeValues().get(Node.SCALAR_VALUE));
      }
      position++;
    }
    return (nodalTemperatures);
  }

}
