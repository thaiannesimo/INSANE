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

package br.ufmg.dees.insane.materialmedia.degeneration;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.GranularMaterial;
import br.ufmg.dees.insane.materialmedia.material.HomogenizedMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.mesh.mesostructure.MesoModelTags;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularAreaGaussPoint;

/**
 * A class representing a square microcontinuum (RVE) assigned to a granular
 * RVE.
 * 
 * @author Pamela Nogueira, Leandro Lopes
 * @since October, 2020
 */
public class GranularSquareMicrocontinuum extends Microcontinuum {

  private static final long serialVersionUID = 1L;

  /** The external description of this microcontinuum. */
  public static final String DESCRIPTION = "GranularSquare";

  /** The characteristic length of this microcontinuum (material particle). */
  private final double lch;

  /**
   * The coordinates of the vertices that define the geometry of this granular
   * "square" microcontinuum.
   */
  private final IMatrix cVertices = new IMatrix(4, 2);

  private final double numberOfFaces;

  private final HalfEdgeDataStructure heds;

  /**
   * Build a granular square microcontinuum (RVE) and its (micro)degenerations.
   * 
   * @param dgnMacro
   *          The (macro)degeneration that contains this microcontinuum.
   * @param nInternalIPs
   *          The number of internal (micro)degenations (integration points) in
   *          each direction for each face.
   * @param nContourIPs
   *          The number of contour (micro)degenations (integration points) in
   *          each subcontour for each face.
   */
  public GranularSquareMicrocontinuum(Degeneration dgnMacro, int nInternalIPs, int nContourIPs) {

    // Build microcontinuum (macro)degeneration
    this.setHeight(0.0);
    this.getDegenerationValues().clear();

    this.setLabel(dgnMacro.getLabel());
    this.setOriginalLabel(dgnMacro.getOriginalLabel());
    this.setRepresentation(dgnMacro.getRepresentation());
    this.setThickness(((PrescribedDegeneration) dgnMacro).getThickness());

    Material homogenizedMat = ((PrescribedDegeneration) dgnMacro).getMaterial();

    // Get (micro)degenerations parameters
    Material granularMat = ((HomogenizedMaterial) homogenizedMat).getMicroscaleMat();
    Material matrixMat = ((GranularMaterial) granularMat).getMatrixMaterial();
    Material particleMat = ((GranularMaterial) granularMat).getParticleMaterial();

    String analysisModelLabel = dgnMacro.getRepresentation().getAnalysisModel().getLabel();
    int beginIndex = MicromorphicMedia.class.getSimpleName().length();
    int endIndex = analysisModelLabel.length();
    AnalysisModel analysisModel = AnalysisModel.createInstance(analysisModelLabel.substring(beginIndex, endIndex));

    ConstitutiveModel constModel = new LinearElasticConstModel(); // CORRETO?

    // Geometric informations
    lch = ((GranularMaterial) granularMat).getRveSize();

    cVertices.setElement(0, 0, -0.5 * lch);
    cVertices.setElement(0, 1, -0.5 * lch);
    cVertices.setElement(1, 0, 0.5 * lch);
    cVertices.setElement(1, 1, -0.5 * lch);
    cVertices.setElement(2, 0, 0.5 * lch);
    cVertices.setElement(2, 1, 0.5 * lch);
    cVertices.setElement(3, 0, -0.5 * lch);
    cVertices.setElement(3, 1, 0.5 * lch);

    // Granular data structure
    this.heds = ((GranularMaterial) granularMat).getGranularDataStructure();
    this.numberOfFaces = heds.getNumberOfFaces();

    IntegrationPoint ip = new GaussPoint();
    IntegrationPoint ipTriangular = new TriangularAreaGaussPoint();

    // Build internal (micro)degeneration
    int dgNumber = 0;
    for (Face face : heds.getFacesList()) {
      ArrayList<Degeneration> faceInternalDegenerations = new ArrayList<Degeneration>();
      if (face.getVertices().size() == 4) {
        dgNumber = nInternalIPs * nInternalIPs;
      } else if (face.getVertices().size() == 3) {
        dgNumber = nInternalIPs;
      }
      for (int i = 0; i < dgNumber; i++) {
        PrescribedDegeneration dgn = new PrescribedDegeneration();
        dgn.setHeight(0.0);
        dgn.setThickness(0.0);
        dgn.getDegenerationValues().clear();
        try {
          if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
            dgn.setMaterial(particleMat);
          }
        } catch (Exception e) {
          dgn.setMaterial(matrixMat);
        }
        faceInternalDegenerations.add(dgn);
      }
      face.setValue("faceInternalDegList", faceInternalDegenerations);
    }

    for (Face face : heds.getFacesList()) {
      if (face.getVertices().size() == 4) {
        int k = 1;
        for (int i = 0; i < nInternalIPs; i++) {
          for (int j = 0; j < nInternalIPs; j++) {
            Representation representation = new Representation();
            INaturalCoords nc = new INaturalCoords();
            nc.setCsi1(ip.getCoord(nInternalIPs - 1, i));
            nc.setCsi2(ip.getCoord(nInternalIPs - 1, j));
            representation.setNaturalcoords(nc);
            representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble(), face)));
            representation.setWeight(ip.getWeight(nInternalIPs - 1, i) * ip.getWeight(nInternalIPs - 1, j));
            representation.setAnalysisModel(analysisModel);
            representation.setCm(constModel);

            ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).get(k - 1).setRepresentation(representation);
            ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).get(k - 1).setLabel("iIP-" + k);
            k++;
          }
        }
      } else if (face.getVertices().size() == 3) {
        int k = 1;
        for (int i = 0; i < nInternalIPs; i++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ipTriangular.getCoord(nInternalIPs - 1, 2 * i));
          nc.setCsi2(ipTriangular.getCoord(nInternalIPs - 1, 2* i + 1));
          representation.setNaturalcoords(nc);
          representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble(), face)));
          representation.setWeight(ipTriangular.getWeight(nInternalIPs - 1, i));
          representation.setAnalysisModel(analysisModel);
          representation.setCm(constModel);

          ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).get(k - 1).setRepresentation(representation);
          ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).get(k - 1).setLabel("iIP-" + k);
          k++;

        }
      } 
    }

    for (Face face : heds.getFacesList()) {
      ListIterator<Degeneration> dgs = ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).listIterator();
      while (dgs.hasNext()) {
        Degeneration dgn = dgs.next();
        dgn.init();
      }
    }

    // Build contour (micro)degenerations
    dgNumber = this.getNumberOfSubcontours(heds.getFacesList().getFirst()) * nContourIPs;

    for (Face face : heds.getFacesList()) {
      ArrayList<Degeneration> faceContourDegenerations = new ArrayList<Degeneration>();
      for (int i = 0; i < dgNumber; i++) {
        PrescribedDegeneration dgn = new PrescribedDegeneration();
        dgn.setHeight(0.0);
        dgn.setThickness(0.0);
        dgn.getDegenerationValues().clear();
        try {
          if ((boolean) face.getValues().get(MesoModelTags.IS_PARTICLE)) {
            dgn.setMaterial(particleMat);
          }
        } catch (Exception e) {
          dgn.setMaterial(matrixMat);
        }
        
        
        faceContourDegenerations.add(dgn);
      }
      face.setValue("faceContourDegList", faceContourDegenerations);
    }

    for (Face face : heds.getFacesList()) {
      int k = 1;
      for (int i = 0; i < this.getNumberOfSubcontours(face); i++) {
        for (int j = 0; j < nContourIPs; j++) {
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getCoord(nContourIPs - 1, j));
          representation.setNaturalcoords(nc);
          representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble(), i, face)));
          representation.setWeight(ip.getWeight(nContourIPs - 1, j));
          representation.setAnalysisModel(analysisModel);
          representation.setCm(constModel);

          ((ArrayList<Degeneration>) face.getValue("faceContourDegList")).get(k - 1).setRepresentation(representation);
          ((ArrayList<Degeneration>) face.getValue("faceContourDegList")).get(k - 1).setLabel("cIP-" + k);
          k++;
        }
      }
    }

    for (Face face : heds.getFacesList()) {
      ListIterator<Degeneration> dgs = ((ArrayList<Degeneration>) face.getValue("faceContourDegList")).listIterator();
      while (dgs.hasNext()) {
        Degeneration dgn = dgs.next();
        dgn.init();
      }
    }

    // Imprimir coordenadas dos nós e PIs
//    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.UK);
//    numberFormat.setMaximumFractionDigits(3);
//    numberFormat.setMinimumFractionDigits(3);
//    for (Face face : heds.getFacesList()) {
//      System.out.println("\n FACE" + " " + face.getId());
//      System.out.println("\n Vertices");
//      
//      for (int i = 0; i < face.getVertices().size(); i++) {
//        double x = face.getLoopList().get(0).getHalfEdgeList().get(i).getVertex().getCoords().getX();
//        double y = face.getLoopList().get(0).getHalfEdgeList().get(i).getVertex().getCoords().getY();
//        System.out.println("\n " + numberFormat.format(x) + " " + numberFormat.format(y));
//      }
//      System.out.println("\n Degeneracoes dominio");
//      for (int i = 0; i < ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).size(); i++) {
//        Degeneration dgs = ((ArrayList<Degeneration>) face.getValue("faceInternalDegList")).get(i);
//        double x = dgs.getRepresentation().getCartesianCoords().getX();
//        double y = dgs.getRepresentation().getCartesianCoords().getY();
//        System.out.println("\n " + numberFormat.format(x) + " " + numberFormat.format(y));
//      }
//      System.out.println("\n Degeneracoes contorno");
//      for (int i = 0; i < ((ArrayList<Degeneration>) face.getValue("faceContourDegList")).size(); i++) {
//        Degeneration dgs = ((ArrayList<Degeneration>) face.getValue("faceContourDegList")).get(i);
//        double x = dgs.getRepresentation().getCartesianCoords().getX();
//        double y = dgs.getRepresentation().getCartesianCoords().getY();
//        System.out.println("\n " + numberFormat.format(x) + " " + numberFormat.format(y));
//      }
//    }

    ((PrescribedDegeneration) dgnMacro).setMaterial(((HomogenizedMaterial) homogenizedMat).getMacroscaleMat());

  }

  /**
   * Return the IVector containing the (micro)cartesian coordinates of a point
   * for quadrilateral and triangular elements.
   * 
   * @param point
   *          The natural coordinates of a point.
   * @param face
   *          The face that contains the point (quadrilateral or triangular).
   * 
   * @return The IVector containing the (micro)cartesian coordinates of a point.
   */
  public double[] getCartesianPointCoords(double[] point, Face face) {

    // this method considers the shape functions of each face

    double a = point[0];
    double b = point[1];

    double[] pointCoords = new double[2];

    ArrayList<Vertex> faceVertices = face.getVertices();

    // quadrilateral
    if (faceVertices.size() == 4) {

      IVector n = new IVector(4);

      double n0 = ((0.25) * (1 - a) * (1 - b));
      double n1 = ((0.25) * (1 + a) * (1 - b));
      double n2 = ((0.25) * (1 + a) * (1 + b));
      double n3 = ((0.25) * (1 - a) * (1 + b));

      n.setElement(0, n0);
      n.setElement(1, n1);
      n.setElement(2, n2);
      n.setElement(3, n3);

      IMatrix verticesCoords = new IMatrix(4, 2);

      verticesCoords.setElement(0, 0, faceVertices.get(0).getCoords().getX());
      verticesCoords.setElement(0, 1, faceVertices.get(0).getCoords().getY());
      verticesCoords.setElement(1, 0, faceVertices.get(1).getCoords().getX());
      verticesCoords.setElement(1, 1, faceVertices.get(1).getCoords().getY());
      verticesCoords.setElement(2, 0, faceVertices.get(2).getCoords().getX());
      verticesCoords.setElement(2, 1, faceVertices.get(2).getCoords().getY());
      verticesCoords.setElement(3, 0, faceVertices.get(3).getCoords().getX());
      verticesCoords.setElement(3, 1, faceVertices.get(3).getCoords().getY());

      for (int i = 0; i < 2; i++) {
        pointCoords[i] = n.dot(verticesCoords.getColumn(i));
      }

      // triangular
    } else if (faceVertices.size() == 3) {

      IVector n = new IVector(3);

      double n0 = a;
      double n1 = b;
      double n2 = 1 - a - b;

      n.setElement(0, n0);
      n.setElement(1, n1);
      n.setElement(2, n2);

      IMatrix verticesCoords = new IMatrix(3, 2);

      verticesCoords.setElement(0, 0, faceVertices.get(0).getCoords().getX());
      verticesCoords.setElement(0, 1, faceVertices.get(0).getCoords().getY());
      verticesCoords.setElement(1, 0, faceVertices.get(1).getCoords().getX());
      verticesCoords.setElement(1, 1, faceVertices.get(1).getCoords().getY());
      verticesCoords.setElement(2, 0, faceVertices.get(2).getCoords().getX());
      verticesCoords.setElement(2, 1, faceVertices.get(2).getCoords().getY());

      for (int i = 0; i < 2; i++) {
        pointCoords[i] = n.dot(verticesCoords.getColumn(i));
      }
    }
    return pointCoords;
  }

  @Override
  public double[] getCartesianPointCoords(double[] point) {
    // this method considers the shape functions of the complete microcontinuum
    double a = point[0];
    double b = point[1];

    IVector n = new IVector(4);

    double n0 = ((0.25) * (1 - a) * (1 - b));
    double n1 = ((0.25) * (1 + a) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 + b));
    double n3 = ((0.25) * (1 - a) * (1 + b));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);

    double[] pointCoords = new double[2];

    for (int i = 0; i < 2; i++) {
      pointCoords[i] = n.dot(cVertices.getColumn(i));
    }

    return pointCoords;
  }

  @Override
  public double[] getCartesianPointCoords(double[] point, int subcontour) {
    // this method considers the complete microcontinuum
    double a = point[0];

    IVector n = new IVector(2);

    double n0 = ((0.5) * (1 - a));
    double n1 = ((0.5) * (1 + a));

    n.setElement(0, n0);
    n.setElement(1, n1);

    IMatrix subcontourVertices = new IMatrix(2, 2);
    if (subcontour < (cVertices.getNumRow() - 1)) {
      cVertices.copySubMatrix(subcontour, 0, 2, 2, 0, 0, subcontourVertices);
    } else {
      cVertices.copySubMatrix(subcontour, 0, 1, 2, 0, 0, subcontourVertices);
      cVertices.copySubMatrix(0, 0, 1, 2, 1, 0, subcontourVertices);
    }

    double[] pointCoords = new double[2];

    for (int i = 0; i < 2; i++) {
      pointCoords[i] = n.dot(subcontourVertices.getColumn(i));
    }

    return pointCoords;
  }

  /**
   * Return the IVector containing the (micro)cartesian coordinates of a point
   * considering each face of the microcontinuum.
   * 
   * @param point
   *          The natural coordinates of the point.
   * @param subcontour
   *          The identifier of a given subcontour of the face that contains
   *          this point.
   * @param face
   *          The face that contains the point and the subcontour.
   * @return The IVector containing the (micro)cartesian coordinates of a point.
   */
  public double[] getCartesianPointCoords(double[] point, int subcontour, Face face) {
    // this method considers each face of the microcontinuum
    double a = point[0];

    IVector n = new IVector(2);

    double n0 = ((0.5) * (1 - a));
    double n1 = ((0.5) * (1 + a));

    n.setElement(0, n0);
    n.setElement(1, n1);

    IMatrix subcontourVertices = null;

    ArrayList<Vertex> faceVerticesList = face.getVertices();

    IMatrix faceVertices = null;

    // quadrilateral
    if (faceVerticesList.size() == 4) {

      faceVertices = new IMatrix(4, 2);

      faceVertices.setElement(0, 0, faceVerticesList.get(0).getCoords().getX());
      faceVertices.setElement(0, 1, faceVerticesList.get(0).getCoords().getY());
      faceVertices.setElement(1, 0, faceVerticesList.get(1).getCoords().getX());
      faceVertices.setElement(1, 1, faceVerticesList.get(1).getCoords().getY());
      faceVertices.setElement(2, 0, faceVerticesList.get(2).getCoords().getX());
      faceVertices.setElement(2, 1, faceVerticesList.get(2).getCoords().getY());
      faceVertices.setElement(3, 0, faceVerticesList.get(3).getCoords().getX());
      faceVertices.setElement(3, 1, faceVerticesList.get(3).getCoords().getY());

      // triangular
    } else if (faceVerticesList.size() == 3) {

      faceVertices = new IMatrix(3, 2);
      faceVertices.setElement(0, 0, faceVerticesList.get(0).getCoords().getX());
      faceVertices.setElement(0, 1, faceVerticesList.get(0).getCoords().getY());
      faceVertices.setElement(1, 0, faceVerticesList.get(1).getCoords().getX());
      faceVertices.setElement(1, 1, faceVerticesList.get(1).getCoords().getY());
      faceVertices.setElement(2, 0, faceVerticesList.get(2).getCoords().getX());
      faceVertices.setElement(2, 1, faceVerticesList.get(2).getCoords().getY());

    }

    subcontourVertices = new IMatrix(2, 2);
    if (subcontour < (faceVertices.getNumRow() - 1)) {
      faceVertices.copySubMatrix(subcontour, 0, 2, 2, 0, 0, subcontourVertices);
    } else {
      faceVertices.copySubMatrix(subcontour, 0, 1, 2, 0, 0, subcontourVertices);
      faceVertices.copySubMatrix(0, 0, 1, 2, 1, 0, subcontourVertices);
    }

    double[] pointCoords = new double[2];

    for (int i = 0; i < 2; i++) {
      pointCoords[i] = n.dot(subcontourVertices.getColumn(i));
    }

    return pointCoords;
  }

  /**
   * Returns the jacobian transformation between domain's cartesian and natural
   * system.
   * 
   * @param point
   *          The natural coordinates of a point.
   * @param face
   *          The face that contains the point.
   * 
   * @return The jacobian transformation between domain's cartesian and natural
   *         system.
   */
  public double getDomainJacobianTransformation(double[] point, Face face) {
    // this method considers each face of the microcontinuum
    double jac = 0.0;

    // quadrilateral
    if (face.getVertices().size() == 4) {
      jac = (0.5 * lch / Math.sqrt(numberOfFaces)) * (0.5 * lch / Math.sqrt(numberOfFaces));

      // triangular
    } else if (face.getVertices().size() == 3) {
      jac = face.faceToPolygon().getArea() * 2;
    }
    return jac;
  }

  @Override
  public double getDomainJacobianTransformation(double[] point) {
    // this method considers the complete microcontinuum
    return (0.5 * lch) * (0.5 * lch);
  }

  @Override
  public double getContourJacobianTransformation(double[] point, int subcontour) {
    // this method considers the complete microcontinuum
    return (0.5 * lch);
  }

  /**
   * Returns the jacobian transformation between a given subcontour's
   * cartesianand natural system.
   * 
   * @param point
   *          The natural coordinates of the point.
   * @param subcontour
   *          The identifier of a given subcontour of the face.
   * @param face
   *          The face that contains the subcontour.
   * @return The jacobian transformation between a given subcontour's
   *         cartesianand natural system.
   */
  public double getContourJacobianTransformation(double[] point, int subcontour, Face face) {
    // this method considers each face
    double jac = 0.0;

    // quadrilateral
    if (face.getVertices().size() == 4) {
      jac = 0.5 * lch / Math.sqrt(numberOfFaces);

      // triangular
    } else if (face.getVertices().size() == 3) {
      ArrayList<Vertex> faceVerticesList = face.getVertices();

      IMatrix faceVertices = new IMatrix(3, 2);
      faceVertices.setElement(0, 0, faceVerticesList.get(0).getCoords().getX());
      faceVertices.setElement(0, 1, faceVerticesList.get(0).getCoords().getY());
      faceVertices.setElement(1, 0, faceVerticesList.get(1).getCoords().getX());
      faceVertices.setElement(1, 1, faceVerticesList.get(1).getCoords().getY());
      faceVertices.setElement(2, 0, faceVerticesList.get(2).getCoords().getX());
      faceVertices.setElement(2, 1, faceVerticesList.get(2).getCoords().getY());

      IMatrix subcontourVertices = new IMatrix(2, 2);
      if (subcontour < (faceVertices.getNumRow() - 1)) {
        faceVertices.copySubMatrix(subcontour, 0, 2, 2, 0, 0, subcontourVertices);
      } else {
        faceVertices.copySubMatrix(subcontour, 0, 1, 2, 0, 0, subcontourVertices);
        faceVertices.copySubMatrix(0, 0, 1, 2, 1, 0, subcontourVertices);
      }

      double dx = subcontourVertices.getElement(1, 0) - subcontourVertices.getElement(0, 0);
      double dy = subcontourVertices.getElement(1, 1) - subcontourVertices.getElement(0, 1);
      double edgeLenght = Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
      jac = 0.5 * edgeLenght;
    }
    return jac;
  }

  /**
   * Return the microcontinuum integration coefficient. Note: For line
   * microcontinuum, returns 1 for quadrilateral or 1/2 for triangular for a
   * plane state.
   * 
   * @param face
   *          The face that is being considered in the integration.
   * 
   * @return The microcontinuum integration coefficient.
   */
  public double getMicrocontinuumCoefficient(Face face) {
    // this method considers each face of the microcontinuum
    double coef = 0.0;

    // quadrilateral
    if (face.getVertices().size() == 4) {
      coef = 1.0;

      // triangular
    } else if (face.getVertices().size() == 3) {
      coef = 0.5;
    }
    return coef;
  }

  @Override
  public double getMicrocontinuumCoefficient() {
    // this method considers the complete microcontinuum
    return 1.0;
  }

  @Override
  public IVector getNormalVector(double[] point, int subcontour) {
    // this method considers the complete microcontinuum
    IVector normal = new IVector(2);
    if (subcontour == 0) {
      normal.setElement(1, -1.0);
    } else if (subcontour == 1) {
      normal.setElement(0, 1.0);
    } else if (subcontour == 2) {
      normal.setElement(1, 1.0);
    } else if (subcontour == 3) {
      normal.setElement(0, -1.0);
    }
    return normal;
  }

  /**
   * Returns the normal vector to the point in a given subcontour contained by a
   * face.
   * 
   * @param point
   *          The natural coordinates of the point.
   * @param subcontour
   *          The identifier of a given subcontour of this microcontinuum.
   * @param face
   *          The face that contains the face.
   * @return The normal vector to the point in a given subcontour.
   */
  public IVector getNormalVector(double[] point, int subcontour, Face face) {
    // this method considers each face of the microcontinuum
    IVector normal = new IVector(2);

    IMatrix subcontourVertices = null;

    ArrayList<Vertex> faceVerticesList = face.getVertices();

    IMatrix faceVertices = null;

    // quadrilateral
    if (faceVerticesList.size() == 4) {

      faceVertices = new IMatrix(4, 2);

      faceVertices.setElement(0, 0, faceVerticesList.get(0).getCoords().getX());
      faceVertices.setElement(0, 1, faceVerticesList.get(0).getCoords().getY());
      faceVertices.setElement(1, 0, faceVerticesList.get(1).getCoords().getX());
      faceVertices.setElement(1, 1, faceVerticesList.get(1).getCoords().getY());
      faceVertices.setElement(2, 0, faceVerticesList.get(2).getCoords().getX());
      faceVertices.setElement(2, 1, faceVerticesList.get(2).getCoords().getY());
      faceVertices.setElement(3, 0, faceVerticesList.get(3).getCoords().getX());
      faceVertices.setElement(3, 1, faceVerticesList.get(3).getCoords().getY());

      // triangular
    } else if (faceVerticesList.size() == 3) {

      faceVertices = new IMatrix(3, 2);
      faceVertices.setElement(0, 0, faceVerticesList.get(0).getCoords().getX());
      faceVertices.setElement(0, 1, faceVerticesList.get(0).getCoords().getY());
      faceVertices.setElement(1, 0, faceVerticesList.get(1).getCoords().getX());
      faceVertices.setElement(1, 1, faceVerticesList.get(1).getCoords().getY());
      faceVertices.setElement(2, 0, faceVerticesList.get(2).getCoords().getX());
      faceVertices.setElement(2, 1, faceVerticesList.get(2).getCoords().getY());
    }

    subcontourVertices = new IMatrix(2, 2);
    if (subcontour < (faceVertices.getNumRow() - 1)) {
      faceVertices.copySubMatrix(subcontour, 0, 2, 2, 0, 0, subcontourVertices);
    } else {
      faceVertices.copySubMatrix(subcontour, 0, 1, 2, 0, 0, subcontourVertices);
      faceVertices.copySubMatrix(0, 0, 1, 2, 1, 0, subcontourVertices);
    }

    double deltaX = subcontourVertices.getElement(1, 0) - subcontourVertices.getElement(0, 0);
    double deltaY = subcontourVertices.getElement(1, 1) - subcontourVertices.getElement(0, 1);

    double norm = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));

    normal.setElement(0, deltaY / norm);
    normal.setElement(1, -1 * deltaX / norm);

    return normal;
  }

  /**
   * Returns the geometric domain of this microcontinuum for the specified face.
   * 
   * @param face
   *          The face that is being considered.
   * 
   * @return The geometric domain.
   */
  public double getGeometricDomain(Face face) {
    // this method considers each face of the microcontinuum
    double geomDomain = 0.0;

    // quadrilateral
    if (face.getVertices().size() == 4) {
      geomDomain = (lch / Math.sqrt(numberOfFaces)) * (lch / Math.sqrt(numberOfFaces));

      // triangular
    } else if (face.getVertices().size() == 3) {
      geomDomain = face.faceToPolygon().getArea();
    }
    return geomDomain;
  }

  @Override
  public double getGeometricDomain() {
    // this method considers the complete microcontinuum
    return lch * lch;
  }

  @Override
  public int getNumberOfSubcontours() {
    // this method considers the complete microcontinuum
    return 4;
  }

  /**
   * Returns the number of subcontours for a specific face.
   * 
   * @param face
   *          The face that is being considered.
   * @return The number of subcontours of the face.
   */
  public int getNumberOfSubcontours(Face face) {
    // this method considers each face of the microcontinuum
    int nSubContours = 0;

    // quadrilateral
    if (face.getVertices().size() == 4) {
      nSubContours = 4;

      // triangular
    } else if (face.getVertices().size() == 3) {
      nSubContours = 3;
    }

    return nSubContours;
  }

  @Override // (2 x 2) integration points.
  public Tensor getSecondOrderGeometricMoment() {
    Tensor tensorGij = new Tensor(2, 2);

    int[] integrationOrder = { 2, 2 };
    IntegrationPoint ip = new GaussPoint();

    double area = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);

    for (int i = 1; i <= 2; i++) {
      for (int j = 1; j <= 2; j++) {

        double value = 0.0;
        for (int m = 0; m < integrationOrder[0]; m++) {
          for (int n = 0; n < integrationOrder[1]; n++) {

            double[] naturalCoords = new double[2];
            naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
            naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);

            double[] pointCoords = this.getCartesianPointCoords(naturalCoords);

            double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n);

            value += 1.0 / area * pointCoords[i - 1] * pointCoords[j - 1] * weight * jac;

          }
        }

        tensorGij.setValue(i, j, value);

      }
    }

    return tensorGij;
  }

  @Override // (3 x 3) integration points.
  public Tensor getFourthOrderGeometricMoment() {
    Tensor tensorGijkl = new Tensor(4, 2);

    int[] integrationOrder = { 3, 3 };
    IntegrationPoint ip = new GaussPoint();

    double area = this.getGeometricDomain();
    double jac = this.getDomainJacobianTransformation(null);

    for (int i = 1; i <= 2; i++) {
      for (int j = 1; j <= 2; j++) {
        for (int k = 1; k <= 2; k++) {
          for (int l = 1; l <= 2; l++) {

            double value = 0.0;
            for (int m = 0; m < integrationOrder[0]; m++) {
              for (int n = 0; n < integrationOrder[1]; n++) {

                double[] naturalCoords = new double[2];
                naturalCoords[0] = ip.getCoord(integrationOrder[0] - 1, m);
                naturalCoords[1] = ip.getCoord(integrationOrder[1] - 1, n);

                double[] pointCoords = this.getCartesianPointCoords(naturalCoords);

                double weight = ip.getWeight(integrationOrder[0] - 1, m) * ip.getWeight(integrationOrder[1] - 1, n);

                value += 1.0 / area * pointCoords[i - 1] * pointCoords[j - 1] * pointCoords[k - 1] * pointCoords[l - 1]
                    * weight * jac;

              }
            }

            tensorGijkl.setValue(i, j, k, l, value);

          }
        }
      }
    }

    return tensorGijkl;
  }

  @Override
  public Tensor getGeometricParameterJ() {
    Tensor parameterJak = new Tensor(2, 2);

    Tensor tensorGmn = this.getSecondOrderGeometricMoment(); // Gmn is a
                                                             // diagonal tensor
                                                             // for a square
                                                             // microcontinuum,
                                                             // hence:

    Tensor tensorGki1 = new Tensor(2, 2);
    tensorGki1.setValue(1, 1, 1.0 / tensorGmn.getValue(1, 1));
    tensorGki1.setValue(2, 2, 1.0 / tensorGmn.getValue(2, 2));

    Tensor tensorGimno = this.getFourthOrderGeometricMoment();

    for (int a = 1; a <= 2; a++) {
      for (int k = 1; k <= 2; k++) {
        double value = 0.0;
        for (int m = 1; m <= 2; m++) {
          for (int n = 1; n <= 2; n++) {
            for (int o = 1; o <= 2; o++) {
              value += Tensor.kroneckerDelta(a, m, n, o) * Tensor.kroneckerDelta(o, k) * tensorGmn.getValue(m, n);
              for (int i = 1; i <= 2; i++) {
                value -= Tensor.kroneckerDelta(a, m, n, o) * 1.0 / 3.0 * tensorGimno.getValue(i, m, n, o)
                    * tensorGki1.getValue(k, i);
              }
            }
          }
        }
        parameterJak.setValue(a, k, value);
      }
    }

    return parameterJak;
  }

  @Override // Jak is a diagonal "arrangement" for a square microcontinuum,
            // hence:
  public Tensor getInverseGeometricParameterJ() {
    Tensor parameterJak = this.getGeometricParameterJ();

    Tensor parameterJak1 = new Tensor(2, 2);
    parameterJak1.setValue(1, 1, 1.0 / parameterJak.getValue(1, 1));
    parameterJak1.setValue(2, 2, 1.0 / parameterJak.getValue(2, 2));

    return parameterJak1;
  }

  @Override
  public Tensor getGeometricParameterK() {
    Tensor parameterKpk = new Tensor(2, 2);

    Tensor parameterJap1 = this.getInverseGeometricParameterJ();

    Tensor tensorGmn = this.getSecondOrderGeometricMoment();

    for (int p = 1; p <= 2; p++) {
      for (int k = 1; k <= 2; k++) {
        double value = 0.0;
        for (int a = 1; a <= 2; a++) {
          for (int m = 1; m <= 2; m++) {
            for (int n = 1; n <= 2; n++) {
              value += parameterJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * tensorGmn.getValue(m, n);
            }
          }
        }
        parameterKpk.setValue(p, k, Tensor.kroneckerDelta(p, k) - value);
      }
    }

    return parameterKpk;
  }

  @Override // Note that: Gin = G * Tensor.kroneckerDelta(i, n), i.e, a
            // spherical tensor for square microcontinuum, so: Gin * Gkm^-1 =
            // Tensor.kroneckerDelta(i, n) * Tensor.kroneckerDelta(k, m)
  public Tensor getGeometricParamenterH() {
    Tensor parameterHmkin = new Tensor(4, 2);

    int dimension = 2;

    for (int m = 1; m <= 2; m++) {
      for (int k = 1; k <= 2; k++) {
        for (int i = 1; i <= 2; i++) {
          for (int n = 1; n <= 2; n++) {
            double value = 1.0 / 2.0 * Tensor.kroneckerDelta(m, i) * Tensor.kroneckerDelta(k, n)
                - 1.0 / (2.0 * (2.0 + dimension)) * Tensor.kroneckerDelta(m, k) * Tensor.kroneckerDelta(i, n);
            parameterHmkin.setValue(m, k, i, n, value);
          }
        }
      }
    }

    return parameterHmkin;
  }

  @Override
  public Tensor getInverseGeometricParamenterH() {
    Tensor parameterHmkin = this.getGeometricParamenterH();

    IMatrix auxiliar = new IMatrix(4, 4);
    int row = 0;
    int column = 0;
    for (int m = 1; m <= 2; m++) {
      for (int k = 1; k <= 2; k++) {

        // Set row
        if (m == 1 && k == 1) {

          row = 0;

        } else if (m == 1 && k == 2) {

          row = 1;

        } else if (m == 2 && k == 1) {

          row = 2;

        } else if (m == 2 && k == 2) {

          row = 3;

        }

        for (int i = 1; i <= 2; i++) {
          for (int n = 1; n <= 2; n++) {

            // Set column
            if (i == 1 && n == 1) {

              column = 0;

            } else if (i == 1 && n == 2) {

              column = 1;

            } else if (i == 2 && n == 1) {

              column = 2;

            } else if (i == 2 && n == 2) {

              column = 3;

            }

            auxiliar.setElement(row, column, parameterHmkin.getValue(m, k, i, n));

          }
        }
      }
    }

    auxiliar = auxiliar.pseudoInverse();

    Tensor parameterHopmk1 = new Tensor(4, 2);

    int o = 0;
    int p = 0;
    int m = 0;
    int k = 0;
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 4; j++) {

        if (i == 0) {
          o = 1;
          p = 1;
        } else if (i == 1) {
          o = 1;
          p = 2;
        } else if (i == 2) {
          o = 2;
          p = 1;
        } else if (i == 3) {
          o = 2;
          p = 2;
        }

        if (j == 0) {
          m = 1;
          k = 1;
        } else if (j == 1) {
          m = 1;
          k = 2;
        } else if (j == 2) {
          m = 2;
          k = 1;
        } else if (j == 3) {
          m = 2;
          k = 2;
        }

        parameterHopmk1.setValue(o, p, m, k, auxiliar.getElement(i, j));

      }
    }

    return parameterHopmk1;
  }

  //////////////////////////////////////////////////////////////////////////////////////
  /*
   * Integrals
   */
  //////////////////////////////////////////////////////////////////////////////////////


  @Override
  @SuppressWarnings("unchecked")
  protected IVector mountConstitutiveModuleColumnByHomogenization(IVector v, byte equilibriumType) throws Exception {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    int dimension = am.getDominion();

    IVector constitutiveColumn = null;
    if (dimension == 2) {
      constitutiveColumn = new IVector(16);
    } else if (dimension == 3) {
      constitutiveColumn = new IVector(45);
    }

    Tensor tkl = new Tensor(2, dimension);
    Tensor skl = new Tensor(2, dimension);
    Tensor mklm = new Tensor(3, dimension);

    for (Face face : heds.getFacesList()) {

      // for a granular microcontinuum, the face contains a list of its
      // internal and contour degenerations

      ArrayList<Degeneration> internalDegenerationsFace = ((ArrayList<Degeneration>) face
          .getValue("faceInternalDegList"));
      int nInternalDegenerations = internalDegenerationsFace.size();
      Tensor[] internalCauchyStress = new Tensor[nInternalDegenerations];
      for (int i = 0; i < nInternalDegenerations; i++) {
        internalCauchyStress[i] = this.getMicroDualInternalVariables(internalDegenerationsFace.get(i), v,
            equilibriumType);
      }

      ArrayList<Degeneration> contourDegenerationsFace = ((ArrayList<Degeneration>) face
          .getValue("faceContourDegList"));
      int nContourDegenerations = contourDegenerationsFace.size();
      Tensor[] contourCauchyStress = new Tensor[nContourDegenerations];
      for (int i = 0; i < nContourDegenerations; i++) {
        contourCauchyStress[i] = this.getMicroDualInternalVariables(contourDegenerationsFace.get(i), v,
            equilibriumType);
      }

      int nSubcontour = this.getNumberOfSubcontours(face);
      int nSubcontourIPs = nContourDegenerations / nSubcontour;

      // area of each subdomain contained by this degeneration
      double geometricDomain = this.getGeometricDomain();

      // t_kl integral for all the contour degenerations of the current face
      for (int k = 1; k <= dimension; k++) {
        for (int l = 1; l <= dimension; l++) {
          double value = 0.0;
          ListIterator<Degeneration> dgs = contourDegenerationsFace.listIterator();
          while (dgs.hasNext()) {
            int index = dgs.nextIndex();
            int subcontour = index / nSubcontourIPs;
            Degeneration dgn = dgs.next();
            double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
            Tensor cauchyStress = contourCauchyStress[index];
            IVector n = this.getNormalVector(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour, face);
            double weight = dgn.getRepresentation().getWeight();
            double jac = this.getContourJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(),
                subcontour, face);
            for (int i = 1; i <= dimension; i++) {
              value += 1 / geometricDomain * pointCoords[k - 1] * cauchyStress.getValue(i, l) * n.getElement(i - 1)
                  * weight * jac;
            }

          }
          tkl.setValue(k, l, value);
        }
      }

      // // t_kl integral for all the domain degenerations of the current face
      // for (int k = 1; k <= dimension; k++) {
      // for (int l = 1; l <= dimension; l++) {
      // double value = 0.0;
      // ListIterator<Degeneration> dgs =
      // internalDegenerationsFace.listIterator();
      // while (dgs.hasNext()) {
      // int index = dgs.nextIndex();
      // Degeneration dgn = dgs.next();
      // double[] pointCoords =
      // dgn.getRepresentation().getCartesianCoords().getCoords();
      // Tensor cauchyStress = internalCauchyStress[index];
      // double weight = dgn.getRepresentation().getWeight();
      // double jac =
      // this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(),
      // face);
      // double coeff = this.getMicrocontinuumCoefficient(face);
      // Tensor cauchyStressDiv =
      // this.getMicroDualInternalVariablesDivergent(dgn, v, equilibriumType);
      //
      // value += 1 / geometricDomain * (cauchyStress.getValue(k, l)
      // + pointCoords[k - 1] * cauchyStressDiv.getValue(l) * weight * jac *
      // coeff);
      //
      // }
      // tkl.setValue(k, l, value);
      // }
      // }

      // s_kl integral for all the internal degenerations of the current face
      for (int k = 1; k <= dimension; k++) {
        for (int l = 1; l <= dimension; l++) {
          double value = 0.0;
          ListIterator<Degeneration> dgs = internalDegenerationsFace.listIterator();
          while (dgs.hasNext()) {
            int index = dgs.nextIndex();
            Degeneration dgn = dgs.next();
            Tensor cauchyStress = internalCauchyStress[index];
            double weight = dgn.getRepresentation().getWeight();
            double jac = this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(),
                face);
            double coeff = this.getMicrocontinuumCoefficient(face);
            value += 1 / geometricDomain * cauchyStress.getValue(k, l) * weight * jac * coeff;
          }
          skl.setValue(k, l, value);
        }
      }

      // m_klm integral for all the contour degenerations of the current face
      for (int k = 1; k <= dimension; k++) {
        for (int l = 1; l <= dimension; l++) {
          for (int m = 1; m <= dimension; m++) {
            double value = 0.0;
            ListIterator<Degeneration> dgs = contourDegenerationsFace.listIterator();
            while (dgs.hasNext()) {
              int index = dgs.nextIndex();
              int subcontour = index / nSubcontourIPs;
              Degeneration dgn = dgs.next();
              double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
              Tensor cauchyStress = contourCauchyStress[index];
              IVector n = this.getNormalVector(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour, face);
              double weight = dgn.getRepresentation().getWeight();
              double jac = this.getContourJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(),
                  subcontour, face);
              for (int i = 1; i <= dimension; i++) {
                value += 1 / geometricDomain * pointCoords[k - 1] * cauchyStress.getValue(i, l) * pointCoords[m - 1]
                    * n.getElement(i - 1) * weight * jac;
              }
            }
            mklm.setValue(k, l, m, value);
          }
        }
      }

      // // m_klm integral for all the domain degenerations of the current face
      // for (int k = 1; k <= dimension; k++) {
      // for (int l = 1; l <= dimension; l++) {
      // for (int m = 1; m <= dimension; m++) {
      // double value = 0.0;
      // ListIterator<Degeneration> dgs =
      // internalDegenerationsFace.listIterator();
      // while (dgs.hasNext()) {
      // int index = dgs.nextIndex();
      // Degeneration dgn = dgs.next();
      // double[] pointCoords =
      // dgn.getRepresentation().getCartesianCoords().getCoords();
      // Tensor cauchyStress = internalCauchyStress[index];
      // Tensor cauchyStressDiv =
      // this.getMicroDualInternalVariablesDivergent(dgn, v, equilibriumType);
      // double weight = dgn.getRepresentation().getWeight();
      // double jac =
      // this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(),
      // face);
      // double coeff = this.getMicrocontinuumCoefficient(face);
      // value += 1 / geometricDomain
      // * (cauchyStress.getValue(k, l) * pointCoords[m - 1] + pointCoords[k -
      // 1]
      // * (cauchyStressDiv.getValue(l) * pointCoords[m - 1] +
      // cauchyStress.getValue(m, l)) * weight * jac
      // * coeff);
      // }
      // mklm.setValue(k, l, m, value);
      // }
      // }
      // }

      constitutiveColumn.add(am.getDualInternalVariablesVector(tkl, skl, mklm));
    }

    return constitutiveColumn;
  }

  /**
   * Return the "dual internal variables divergent" of the microscopic motion
   * (inside microcontinuum) in a provided point due to an elementary state.
   * Note: Suitable only for (macro)internal variable elementary states.
   * 
   * @param dgn
   *          The (micro)degeneration located in the point.
   * @param v
   *          = [epsilon, phi, gamma] A particular set of internal variables in
   *          an elementary state.
   * @param equilibriumType
   *          Equilibrium type: 1 - "Tangent", 2 - "Secant" and 3 - "Elastic".
   * 
   * @return The "dual internal variables" of the microscopic motion (inside
   *         microcontinuum) in a provided point due to an elementary state.
   */
  private Tensor getMicroDualInternalVariablesDivergent(Degeneration dgn, IVector v, byte equilibriumType)
      throws Exception {
    Representation repr = dgn.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    Tensor dispSecondGrad = this.getMicroInternalVariablesGradient(dgn, v);

    int dimension = am.getDominion();

    IVector dualIntVarGradVector = new IVector(dimension);

    // sigma_il,i = D_iljk,i * u'k,j + D_ijkl * u'_k,ji

    // D_ijkl * u'_k,ji
    // Tensor constTensor = null;

    // if (equilibriumType == (byte) 1) {
    // constTensor =
    // am.getDualInternalVariablesOperatorTensor(repr.getCm().mountCt(am,
    // dgn.getMaterial(), repr.getConstitutiveVariables()));
    // } else if (equilibriumType == (byte) 2) {
    // constTensor =
    // am.getDualInternalVariablesOperatorTensor(repr.getCm().mountCs(am,
    // dgn.getMaterial(), repr.getConstitutiveVariables()));
    // } else if (equilibriumType == (byte) 3) {
    // constTensor =
    // am.getDualInternalVariablesOperatorTensor(repr.getCm().mountC(am,
    // dgn.getMaterial(), repr.getConstitutiveVariables()));
    // }

    Tensor constTensor = am.getDualInternalVariablesOperatorTensor(dgn.getMaterial().getPs());

    for (int l = 1; l <= dimension; l++) {
      double value = 0.0;
      for (int i = 1; i <= dimension; i++) {
        for (int j = 1; j <= dimension; j++) {
          for (int k = 1; k <= dimension; k++) {

            value += constTensor.getValue(i, l, j, k) * dispSecondGrad.getValue(k, j, i);
          }
        }
      }
      dualIntVarGradVector.setElement(l - 1, value);
    }

    dualIntVarGradVector = am.modifyDualInternalVariablesVector(dualIntVarGradVector, this.getGeometricProperties());

    Tensor dualIntVarGrad = new Tensor(1, dimension);
    for (int l = 1; l <= dimension; l++) {
      dualIntVarGrad.setValue(l, dualIntVarGradVector.getElement(l - 1));
    }

    return dualIntVarGrad;
  }

  /**
   * Return the gradient of the internal variables of the microscopic motion
   * (inside microcontinuum) in a provided point. Note: u'_k,ji = 2 * J_ap1 *
   * δ_ajim * Em * epsilon_pk + Hijqn1 * gamma_kqn
   *
   * 
   * @param dgn
   *          The (micro)degeneration located in the point.
   * @param v
   *          = [epsilon, phi, gamma] A particular set of internal variable of
   *          this degeneration.
   * 
   * @return The internal variables gradient of the microscopic motion (inside
   *         microcontinuum) in a provided point.
   */
  private Tensor getMicroInternalVariablesGradient(Degeneration dgn, IVector v) {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();

    Tensor epsilon = am.getRelativeDeformationTensor(v);
    Tensor gamma = am.getMicrodeformationGradientTensor(v);

    double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();

    Tensor parametroJap1 = this.getInverseGeometricParameterJ();
    Tensor parameterHijqn1 = this.getInverseGeometricParamenterH();

    int dimension = am.getDominion();
    Tensor displacementSecondGradient = new Tensor(3, dimension);

    for (int k = 1; k <= dimension; k++) {
      for (int j = 1; j <= dimension; j++) {
        for (int i = 1; i <= dimension; i++) {
          double value = 0.0;
          for (int a = 1; a <= dimension; a++) {
            for (int p = 1; p <= dimension; p++) {
              for (int m = 1; m <= dimension; m++) {
                value += 2 * parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, j, i, m) * pointCoords[m - 1]
                    * epsilon.getValue(p, k);
              }
            }
          }

          for (int q = 1; q <= dimension; q++) {
            for (int n = 1; n <= dimension; n++) {
              value += parameterHijqn1.getValue(i, j, q, n) * gamma.getValue(k, q, n);
            }
          }

          displacementSecondGradient.setValue(k, j, i, value);
        }
      }
    }

    return displacementSecondGradient;
  }

}