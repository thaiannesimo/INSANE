/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositAnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.analysismodel.ContactLinePlane;
import br.ufmg.dees.insane.analysismodel.ContactLineSolid;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.H20;
import br.ufmg.dees.insane.model.femmodel.shape.H8;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation1D;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation3D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * A class representing a Composite elemente with one layer.
 * 
 * @author Saulo Silvestre, Roque Pitangueira
 * @since January 2013
 */

public class ReinforcedElement extends CompositeElement {

  private static final long serialVersionUID = 1L;

  /**
   * Return the number of degress of freedom of this parent.
   * 
   * @return The number of degrees of freedom.
   */
  public int getParentNumberOfDegreesOfFreedom() {

    return ((CompositAnalysisModel) this.getAnalysisModel()).getParentNumberOfDOF(this.getParentIncidence().size());

  }

  /** {@inheritDoc} */
  public double getElmCoefficient() {
    return 1.0;
  }

  /**
   * returna o número de graus de liberdade de cada camada.
   * 
   * @param i index of layer
   * @return nDOF DnOF
   */
  public int getLayerNDOF(int i) {

    int nDOF = this.getLayer(i).getIncidence().size();

    return nDOF;
  }

  /**
   * Returns the parent cartesian nodal coordinates matrix of this Element.
   * 
   * @return The cartesian nodal coordinates matrix.
   */
  public IMatrix getParentCartesianNodalCoordsMatrix() {

    IMatrix cN = new IMatrix(this.getParentIncidence().size(),
        ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel().getDominion());
    ListIterator<ElementNode> nds = this.getParentIncidence().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel()
          .getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * Return the IVector containing the cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * @return The IVector containing the cartesian coordinates of a point.
   */
  public IVector getParentCartesianPointCoords(double[] point) {

    IMatrix matrixN = ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel()
        .getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
    IVector pointCoords = new IVector(matrixN.getNumRow());
    pointCoords.mul(matrixN, this.getParentCartesianNodalCoordsVector());
    return pointCoords;
  }

  /**
   * {@inheritDoc}
   */
  public void setDOFLabels() {

    ArrayList<ElementNode> incidence = this.getParentIncidence();
    ArrayList<StringPointValues> nodalDOFlabels = ((CompositeReinforcedConcrete) (this.getAnalysisModel()))
        .getParentAnalysisModel().getDOFLabels(incidence.size());
    ListIterator<ElementNode> nodes = incidence.listIterator();
    int i = 0;
    StringPointValues oldDOFs = new StringPointValues();
    StringPointValues newDOFs = new StringPointValues();
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      newDOFs = nodalDOFlabels.get(i);
      node.setDofLables(newDOFs);
      if (node.getNodeValues(Node.DOF_LABELS) == null) {
        incidence.get(i).init(newDOFs);
      } else {
        oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        if (newDOFs.getSize() > oldDOFs.getSize()) {
          incidence.get(i).init(newDOFs);
        }
      }
      i++;
    }

    ListIterator<Layer> layers = this.getLayers().listIterator();

    while (layers.hasNext()) {

      Layer l = layers.next();
      ArrayList<ElementNode> layerincidence = l.getIncidence();

      ArrayList<StringPointValues> layerNodalDOFlabels = ((ReinforcedLayer) l).getBondAnalysisModel()
          .getDOFLabels(layerincidence.size());
      ListIterator<ElementNode> layerNodes = layerincidence.listIterator();
      i = 0;
      StringPointValues layerOldDOFs = new StringPointValues();
      StringPointValues layerNewDOFs = new StringPointValues();
      while (layerNodes.hasNext()) {
        ElementNode node = layerNodes.next();
        layerNewDOFs = layerNodalDOFlabels.get(i);
        node.setDofLables(layerNewDOFs);
        if (node.getNodeValues(Node.DOF_LABELS) == null) {
          layerincidence.get(i).init(layerNewDOFs);
        } else {
          layerOldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          if (layerNewDOFs.getSize() > layerOldDOFs.getSize()) {
            layerincidence.get(i).init(layerNewDOFs);
          }
        }
        i++;
      }

    }
  }

  /**
   * Retona as coordenadas de de um ponto sobre a camaada de armadura no sistema
   * local do elemento pai.
   * 
   * @param layerId identificação da camada
   * @param embeddedNaturalCoords coordenadas do ponto no sistema local da
   *          camada
   * @return parentNaturalCoords
   */
  public double[] getPointInParentelLocalsystem(int layerId, double[] embeddedNaturalCoords) {

    IPoint3d ePG = new IPoint3d();
    IVector coCar = (((ReinforcedLayer) this.getLayer(layerId))).getCartesianPointCoords(embeddedNaturalCoords);
    ePG.setX(coCar.getElement(0));
    ePG.setY(coCar.getElement(1));
    if (this.getAnalysisModel().getDominion() > 2) {
      ePG.setZ(coCar.getElement(2));
    }
    IPoint3d pPG = this.getParentNaturalCoords(ePG);
    double[] parentNaturalCoords = pPG.getCoords();
    return parentNaturalCoords;
  }

  /** {@inheritDoc} */
  public void setListOfSegments(List<Segment> listOfSegments) {

  }

  /**
   * Sets the bond analysis.
   * 
   * @param f at f
   */
  public void setParentAnalysisModel(AnalysisModel f) {
    ((CompositeReinforcedConcrete) this.getAnalysisModel()).setParentAnalysisModel(f);
  }

  /** {@inheritDoc} */
  public void init() {

    // Ajustando a incidencia
    this.getIncidence().listIterator();
    ListIterator<ElementNode> inc = this.getIncidence().listIterator();
    while (inc.hasNext()) {
      this.addParentNode(inc.next());
    }

    ListIterator<Layer> lay = this.getLayers().listIterator();
    while (lay.hasNext()) {
      ListIterator<ElementNode> layerInc = lay.next().getIncidence().listIterator();
      while (layerInc.hasNext()) {
        this.addNode(layerInc.next());
      }
    }

    // fim do ajuste de incidencia

    super.initIntegrationOrder();

    // creating correct number of degenerations
    int dgNumber = this.getIntegrationOrder()[0];
    if (this.getIntegrationOrder()[1] != 0) {
      dgNumber = dgNumber * this.getIntegrationOrder()[1];
    }
    if (this.getIntegrationOrder()[2] != 0) {
      dgNumber = dgNumber * this.getIntegrationOrder()[2];
    }
    for (int i = 1; i < dgNumber; i++) {
      this.addDegeneration(this.getDegenerations().get(0));
    }
    super.initLayers();
    this.initAnalysisModel();
    this.initDegenerations();
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      dgn.init();
    }
    this.setDOFLabels();
    super.setElementGlobalIndexes();
    super.setProblemDriver();
  }

  /**
   * {@inheritDoc}
   */
  public void initDegenerations() {

    if ((this.getShape()) instanceof H8 || this.getShape() instanceof H20) {
      int k = 1;
      IntegrationPoint ip = new GaussPoint();
      for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
        for (int j = 0; j < (this.getIntegrationOrder()[1]); j++) {
          for (int m = 0; m < (this.getIntegrationOrder()[2]); m++) {
            Representation representation = new Representation();
            INaturalCoords nc = new INaturalCoords();
            nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
            nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
            nc.setCsi3(ip.getCoord(this.getIntegrationOrder()[0] - 1, m));
            representation.setNaturalcoords(nc);
            representation.setWeight(
                ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j)
                    * ip.getWeight(this.getIntegrationOrder()[0] - 1, m));
            representation
                .setAnalysisModel(((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel());
            representation.setCm(this.getConstitutiveModel());
            (this.getDegenerations().get(k - 1)).setRepresentation(representation);
            (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
            k++;
          }
        }
      }

    } else {
      int k = 1;
      IntegrationPoint ip = new GaussPoint();
      int int1 = this.getIntegrationOrder()[0];
      int int2 = this.getIntegrationOrder()[1];

      for (int i = 0; i < int1; i++) {
        for (int j = 0; j < int2; j++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
          nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, j));
          representation.setNaturalcoords(nc);
          representation.setWeight(
              ip.getWeight(this.getIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getIntegrationOrder()[0] - 1, j));
          representation
              .setAnalysisModel(((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel());
          representation.setCm(this.getConstitutiveModel());
          (this.getDegenerations().get(k - 1)).setRepresentation(representation);
          (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
          k++;
        }
      }
    }
  }

  /** {@inheritDoc} */
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {

    if (this.getAnalysisModel().getDominion() == 2) {
      LagrangeanExtrapolation2D extra = new LagrangeanExtrapolation2D(natCoords, value);
      IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
      IVector values = new IVector(nodeNatCoords.getNumCol());
      for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
        IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
        values.setElement(i, extra.extrapolateTo(p));
      }
      return values;
    } else {
      LagrangeanExtrapolation3D extra = new LagrangeanExtrapolation3D(natCoords, value);
      IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
      IVector values = new IVector(nodeNatCoords.getNumCol());
      for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
        IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i),
            nodeNatCoords.getElement(2, i));
        values.setElement(i, extra.extrapolateTo(p));
      }
      return values;
    }
  }

  /**
   * Updates all variables of this element based on the nodal variables state.
   */
  public void update() {

    ListIterator<Degeneration> mps = getDegenerations().listIterator();
    ListIterator<Layer> layer = this.getLayers().listIterator();
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      degeneration.update();
    }
    while (layer.hasNext()) {
      Layer lay = layer.next();
      lay.update();
    }

  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof TimoshenkoSpaceFrame || am instanceof ContactLinePlane
        || am instanceof ContactLineSolid) {

      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  public IVector extrapolatesToLayerNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value, int id) {

    Layer layer = this.getLayer(id);
    LagrangeanExtrapolation1D extra = new LagrangeanExtrapolation1D(natCoords, value);
    IMatrix nodeNatCoords = layer.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < value.size(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), 0.0);
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */
  public IMatrix getExtrapolatedNodalPointInternalVariables() {

    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();

    int parentNIV = ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel()
        .getNumberOfInternalVariables();
    int parentDegSize = this.getDegenerations().size();
    IMatrix allValues = new IMatrix(parentNIV, parentDegSize);
    for (int i = 0; i < parentDegSize; i++) {
      Degeneration dg = (this.getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }
    IMatrix values = new IMatrix(parentNIV, this.getParentIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      values.setRow(i, extrapolated);
    }
    return values;

  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in all
   * element nodes. This method places all Extrapolated Internal Variables at
   * each node in one column of output matrix.
   * 
   * @param id id
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         nodes.
   */
  public IMatrix getLayerExtrapolatedNodalPointInternalVariables(int id) {

    ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
    // Layer layer = this.getLayer(id);

    int parentNIV = ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel()
        .getNumberOfInternalVariables();
    int parentDegSize = this.getDegenerations().size();
    IMatrix allValues = new IMatrix(parentNIV, parentDegSize);
    for (int i = 0; i < parentDegSize; i++) {
      Degeneration dg = (this.getDegenerations().get(i));
      coords.add(dg.getRepresentation().getNaturalcoords());
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
      for (int j = 0; j < iv.getSize(); j++) {
        allValues.setElement(j, i, iv.getElement(j));
      }
    }
    IMatrix values = new IMatrix(parentNIV, this.getParentIncidence().size());
    for (int i = 0; i < allValues.getNumRow(); i++) {
      ArrayList<Double> a = allValues.getRow(i);
      IVector extrapolated = extrapolatesToNodes(coords, a);
      values.setRow(i, extrapolated);
    }
    return values;
  }

  /** inicializa o modelo de análise composto. */
  public void initAnalysisModel() {

    ListIterator<Layer> layers = this.getLayers().listIterator();
    String text = "";

    while (layers.hasNext()) {

      ReinforcedLayer layer = (ReinforcedLayer) layers.next();
      text = layer.getAnalysisModel().getLabel();
      if (((CompositeReinforcedConcrete) this.getAnalysisModel()).getLayerAnalysisModel(text) == null) {
        ((CompositeReinforcedConcrete) this.getAnalysisModel())
            .addlayerAnalysisModel(AnalysisModel.createInstance(text));
      }

      text = layer.getBondAnalysisModel().getLabel();
      if (((CompositeReinforcedConcrete) this.getAnalysisModel()).getBondAnalysisModel(text) == null) {
        ((CompositeReinforcedConcrete) this.getAnalysisModel())
            .addBondAnalysisModel(AnalysisModel.createInstance(text));
      }

    }

  }

  /**
   * Returns the given point in natural coordinates.
   * 
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getParentNaturalCoords(IPoint3d aPoint) {
    // DecimalFormat fmt = new DecimalFormat();
    // fmt.applyPattern("##0.0000000");

    IMatrix cn = this.getParentCartesianNodalCoordsMatrix(); // Nodes
                                                             // Coordinates
    IMatrix dl = this.getShape().getDerivedShapeFunction(new double[3], cn); // Local
    // derivatives
    int numberOfComponents = dl.getNumRow();
    IVector stepXYZ = aPoint.toVector(); // Cartesian coordinates
    stepXYZ.setSize(numberOfComponents);
    IVector stepRST = new IVector(numberOfComponents); // Natural
    // coordinates
    IVector rstInc = new IVector(numberOfComponents); // Natural
    // coordinates
    // increment

    double tol = 1.0e-11; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      IMatrix tangent = this.getShape().getDerivedShapeFunction(stepRST.toDoubleArray(), cn);
      tangent.mul(cn);
      double detOfTangent = tangent.determinantLU();
      if (Math.abs(detOfTangent) < 1.0e-8) {
        System.out.println("*** Warning @ getNaturalCoords(@Element # " + this.getLabel()
            + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = "
            + detOfTangent + " < 10^-8 at (" + aPoint.getX() + "," + aPoint.getY() + ")");
      }
      IMatrix inverseOfTangent = tangent.pseudoInverse();

      if (Math.abs(detOfTangent) <= tol) {
        rstInc.zero();
      } else {

        IVector iterationXYZ = this.getParentCartesianPointCoords(stepRST.toDoubleArray());
        iterationXYZ.setSize(numberOfComponents);
        IVector xyzInc = new IVector(numberOfComponents);
        xyzInc.sub(stepXYZ, iterationXYZ);
        inverseOfTangent.transpose();
        rstInc = inverseOfTangent.mul(xyzInc);
        stepRST.add(rstInc);
        if (convergence(rstInc, stepRST, tol) && convergence(xyzInc, stepXYZ, tol)) {
          break;
        }
      }
    }
    stepRST.setSize(3);
    return (new IPoint3d(stepRST.getElement(0), stepRST.getElement(1), stepRST.getElement(2)));
  }

  /**
   * 
   * @param dV dv
   * @param v v
   * @param tol tol
   * @return convergence
   */
  private boolean convergence(IVector dV, IVector v, double tol) {
    return dV.norm() / v.norm() < tol;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @param i index of layer.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariablesOfLayer(double[] a, int i) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    IVector layerDispl = new IVector(layer.getStateVariables(this.getAnalysisModel().getNumberOfDOF(1)));
    IVector parentDispl = new IVector(this.getParentStateVariables());
    IVector displ = new IVector(parentDispl.getSize() + layerDispl.getSize());
    displ.add2(parentDispl, 0);
    displ.add2(layerDispl, parentDispl.getSize());

    CompositeReinforcedConcrete analysisModel = (CompositeReinforcedConcrete) (this.getAnalysisModel());
    IMatrix parentCn = this.getParentCartesianNodalCoordsMatrix();
    IPoint3d ePG = new IPoint3d();
    double[] embeddedNaturalCoords = a;
    IVector coCar = layer.getCartesianPointCoords(embeddedNaturalCoords);
    ePG.setX(coCar.getElement(0));
    ePG.setY(coCar.getElement(1));
    IPoint3d pPG = this.getParentNaturalCoords(ePG);
    double[] parentNaturalCoords = pPG.getCoords();
    IMatrix patentD = this.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
    IVector cosDir = this.getLayerDirectorsCosines(embeddedNaturalCoords, i);

    IMatrix embeddedCn = this.getLayerCartesianNodalCoordsMatrix(i);
    IMatrix embeddedD = layer.getShape().getDerivedShapeFunction(embeddedNaturalCoords, embeddedCn);

    IMatrix b = analysisModel.getLayerInternalVariablesOperator(patentD, parentCn, embeddedD, embeddedCn, cosDir);
    IMatrix bs = analysisModel.getBs(patentD, parentCn, cosDir);
    IMatrix bb = analysisModel.getBondInternalVariablesOperator(embeddedD, embeddedCn);
    IVector slip = bb.mul(layerDispl);
    IVector stelldefotmation = bs.mul(parentDispl);
    stelldefotmation.add(slip);
    IVector layerPointInternalVariables = b.mul(displ);

    return layerPointInternalVariables;
  }

  /**
   * Return the slip in a provided point of layer.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @param i index of layer.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariablesOfBond(double[] a, int i) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    IVector nodalSlip = new IVector(layer.getStateVariables(layer.getIncidence().size()));
    Shape shape = layer.getShape();
    IMatrix shapeFunction = (shape.getShapeFunction(a, null).toMatrix()).transpose3();
    IVector slip = shapeFunction.mul(nodalSlip);
    return slip;
  }

  /**
   * Return the Internal Variables in a provided point of layer.
   * 
   * @param dg degeneration of layer.
   * @param i index of layer.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariablesOfLayer(Degeneration dg, int i) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    if (dg.getOriginalLabel().equals(layer.getDegenerations().get(0).getOriginalLabel())) {

      double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
      IVector e = this.getPointInternalVariablesOfLayer(a, i);
      return e;

    } else {

      return null;
    }
  }

  /**
   * Return the slip in a provided degeneration of layer surface .
   * 
   * @param dg degeneration of bond.
   * @param i index of layer.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariablesOfBond(Degeneration dg, int i) {

    if (dg.getOriginalLabel()
        .equals(((ReinforcedLayer) this.getLayer(i)).getBondDegenerations().get(0).getOriginalLabel())) {
      double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
      return this.getPointInternalVariablesOfBond(a, i);

    } else {

      return null;
    }
  }

  /**
   * Método que converte as coordenadas naturais no sistema de coordenadas da
   * layer para o sistema de coordenadas do elemento mãe.
   * 
   * @param i Index of Layer
   * @param embeddedNaturalCoords coordenadas naturais no layer
   * @return parentNaturalCoords Coordenadas naturais segundo o sistema de
   *         coordenadas do elemento mae
   * 
   */
  public double[] coordinateConversion(int i, double[] embeddedNaturalCoords) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    IPoint3d ePG = new IPoint3d();
    IVector coCar = layer.getCartesianPointCoords(embeddedNaturalCoords);
    ePG.setX(coCar.getElement(0));
    ePG.setY(coCar.getElement(1));
    IPoint3d pPG = this.getParentNaturalCoords(ePG);
    double[] parentNaturalCoords = pPG.getCoords();
    return parentNaturalCoords;
  }

  /**
   * Return the Internal Variables in a provided point of Parent element.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariablesOfParent(double[] a) {

    AnalysisModel analysisModel = ((CompositeReinforcedConcrete) this.getAnalysisModel()).getParentAnalysisModel();
    Shape shape = this.getShape();
    IMatrix c = this.getParentCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getParentStateVariables());
    IMatrix t = analysisModel.getTransformationMatrix(shape.getDerivedShapeFunction(a, c), c);
    IMatrix matrixB;
    if (analysisModel instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) analysisModel).getLocalCoords(analysisModel.getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) analysisModel).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = analysisModel.getInternalVariablesOperator(shape.getDerivedShapeFunction(a, c),
          shape.getSecondDerivedShapeFunction(a, c), shape.getShapeFunction(a, c), c);
    }
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

    return (matrixB.mul(t.mul(displ)));
  }

  /**
   * Return the Stresses in a provided point of parent Element.
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariablesOfParent(double[] a) throws Exception {
    return this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariablesOfParent(a));
  }

  /**
   * Return the Stresses in a provided point of layer index i.
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @param i Index of layer
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariablesOfLayer(double[] a, int i) throws Exception {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    return layer.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariablesOfLayer(a, i));
  }

  /**
   * Return the Stresses in a provided point of layer index i.
   * 
   * @param dg degeneration
   * @param i Index of layer
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariablesOfLayer(Degeneration dg, int i) throws Exception {

    // ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    return dg.mountDualInternalVariableVector(this.getPointInternalVariablesOfLayer(dg, i));
  }

  /**
   * Return the Stresses in a provided point of layer index i.
   * 
   * @param dg degeneration
   * @param i Index of layer
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariablesOfBond(Degeneration dg, int i) throws Exception {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    return layer.getBondDegenerations().get(0)
        .mountDualInternalVariableVector(this.getPointInternalVariablesOfBond(dg, i));
  }

  /**
   * Return the BondStresses in a provided point of layer index i.
   * 
   * @param a The array containing the tree natural coordinates of point.
   * @param i Index of layer
   * @return sigma The IVector containing the dual internal variables in a
   *         provided point
   * @throws Exception An Exception can be thrown
   */
  public IVector getPointDualInternalVariablesOfBond(double[] a, int i) throws Exception {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(i);
    IVector slip = this.getPointInternalVariablesOfBond(a, i);
    return layer.getBondDegenerations().get(0).mountDualInternalVariableVector(slip);
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes
   * of Parent Element. This method places all Internal Variables at each node
   * in one column of output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariablesOfParetElement() {

    Shape shape = this.getShape();
    AnalysisModel analysisModel = ((CompositAnalysisModel) this.getAnalysisModel()).getParentAnalysisModel();

    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(analysisModel.getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalInternalVar.setColumn(i, this.getPointInternalVariablesOfParent(aNodeNatCoord));
    }
    return nodalInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariablesOfParent() throws Exception {

    Shape shape = this.getShape();
    AnalysisModel analysisModel = ((CompositAnalysisModel) this.getAnalysisModel()).getParentAnalysisModel();

    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(analysisModel.getNumberOfDualInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalDualInternalVar.setColumn(i, this.getPointDualInternalVariablesOfParent(aNodeNatCoord));
    }
    return nodalDualInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes
   * of Parent Element. This method places all Internal Variables at each node
   * in one column of output matrix.
   * 
   * @param id index of layer
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariablesOfLayer(int id) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(id);
    Shape shape = layer.getShape();
    AnalysisModel analysisModel = layer.getAnalysisModel();
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(analysisModel.getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalInternalVar.setColumn(i, this.getPointInternalVariablesOfLayer(aNodeNatCoord, id));
    }
    return nodalInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes
   * of layer Element. This method places all Internal Variables at each node in
   * one column of output matrix.
   * 
   * @param id index of layer
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariablesOfBond(int id) {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(id);
    Shape shape = layer.getShape();
    AnalysisModel analysisModel = layer.getAnalysisModel();
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalInternalVar = new IMatrix(analysisModel.getNumberOfInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // to nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // to natural coords. (xi, eta, zeta)
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalInternalVar.setColumn(i, this.getPointInternalVariablesOfBond(aNodeNatCoord, id));
    }
    return nodalInternalVar;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes
   * @param id index of Layer.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariablesOfLayer(int id) throws Exception {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(id);
    Shape shape = layer.getShape();
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix nodalDualInternalVar = new IMatrix(1, natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      nodalDualInternalVar.setColumn(i, this.getPointDualInternalVariablesOfLayer(aNodeNatCoord, id));
    }
    return nodalDualInternalVar;
  }

  /**
   * Return the IMatrix containing the Bond Stress in all element nodes. This
   * method places all bond stress at each node in one column of output matrix.
   * 
   * @return nodal Bond stress in all element nodes
   * @param id index of Layer.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariablesOfBond(int id) throws Exception {

    ReinforcedLayer layer = (ReinforcedLayer) this.getLayer(id);
    Shape shape = layer.getShape();
    AnalysisModel analysisModel = layer.getBondAnalysisModel();
    IMatrix natCoords = shape.getNaturalNodalCoords();
    IMatrix bondStress = new IMatrix(analysisModel.getNumberOfDualInternalVariables(), natCoords.getNumCol());
    double[] aNodeNatCoord = new double[natCoords.getNumRow()];
    // this for is to look for all nodal points
    for (int i = 0; i < natCoords.getNumCol(); i++) {
      // this for is to look for the coordinates xi, eta, zeta.
      for (int j = 0; j < natCoords.getNumRow(); j++) {
        aNodeNatCoord[j] = natCoords.getElement(j, i);
      }
      bondStress.setColumn(i, this.getPointDualInternalVariablesOfBond(aNodeNatCoord, id));
    }
    return bondStress;
  }

  /**
   * Returns the Dual Internal Variables in a degeneration of layer.
   * 
   * @param dg The degeneration.
   * @param i id of layer
   * @return The IVector containing the Dual Internal Variables in a material
   *         point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationDualInternalVariablesofLayer(Degeneration dg, int i) throws Exception {

    return dg.mountDualInternalVariableVector(this.getPointInternalVariablesOfLayer(dg, i));
  }

  /**
   * Returns the Dual Internal Variables in a degeneration of bond.
   * 
   * @param dg The degeneration. * @param i id of layer
   * @return The IVector containing the Dual Internal Variables in a material
   *         point
   * @throws Exception An Exception can be thrown
   */
  public IVector getDegenerationDualInternalVariablesofBond(Degeneration dg, int i) throws Exception {

    return dg.mountDualInternalVariableVector(this.getPointInternalVariablesOfBond(dg, i));
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {

    return this.getNodalPointInternalVariablesOfParetElement();
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes.
   * This method places all Internal Variables at each node in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getNodalPointDualInternalVariables() throws Exception {
    return this.getNodalPointDualInternalVariablesOfParent();
  }

}
