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

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to create frame spherical domes.
 * 
 * @author Nassrrlh, Jale Peterson.
 * @since 03/03/2011
 */

public class DrawFrameSphericalDomeDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelRaySize;
  private JLabel labelAngleHor;
  private JLabel labelAngleVer;
  private JLabel labelSubTropic;
  private JLabel labelSubMeridian;
  private JLabel warning;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldRaySize;
  private DecimalField fieldAngleHor;
  private DecimalField fieldAngleVer;
  private DecimalField fieldSubTropic;
  private DecimalField fieldSubMeridian;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // radio buttons
  private JRadioButton zPositive;
  private JRadioButton zNegative;

  // panels
  private JPanel panelVertex;
  private JPanel panelZOrientation;
  private JPanel panelAngles;
  private JPanel panelSubdivisions;
  private JPanel panelRay;

  private InternalInterface intFrame;
  private HalfEdgeDataStructure dataStructure;
  private Controller controller;
  private DrawingArea da;
  private ViewState state;
  private ResourceBundle bundle;

  private IPoint3d vCoords;
  private int subTropic;
  private int subMeridian;
  private double angleHor;
  private double angleVer;
  private double x, y, z;
  private double ray;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   */
  public DrawFrameSphericalDomeDialog(InternalInterface parent, boolean modal) {
    super(parent.getOwner(), modal);
    this.intFrame = parent;
    this.controller = (Controller) ((IView) intFrame.getView()).getController();
    this.da = ((IView) intFrame.getView()).getDrawingArea();
    this.dataStructure = ((Controller) ((IView) parent.getView()).getController()).getModel();
    this.state = ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL",
        intFrame.getOwner().getLocale());
    initComponents();
  }

  // ****************************************************************************

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(300, 305);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDFSDTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSDVertexCenter"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 140, 100);
    getContentPane().add(panelVertex);

    // label vertex coordinate X
    labelVCoordX = new JLabel();
    labelVCoordX.setText(bundle.getString("dlgCoordX2"));
    labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordX);
    labelVCoordX.setBounds(10, 15, 65, 25);

    // field vertex 1 coordinate X
    fieldVCoordX = new DecimalField();
    fieldVCoordX.setText("0.0");
    fieldVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordX);
    fieldVCoordX.setBounds(80, 15, 50, 25);

    // label vertex coordinate Y
    labelVCoordY = new JLabel();
    labelVCoordY.setText(bundle.getString("dlgCoordY2"));
    labelVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordY);
    labelVCoordY.setBounds(10, 40, 65, 25);

    // field vertex coordinate Y
    fieldVCoordY = new DecimalField();
    fieldVCoordY.setText("0.0");
    fieldVCoordY.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordY);
    fieldVCoordY.setBounds(80, 40, 50, 25);

    // label vertex coordinate Z
    labelVCoordZ = new JLabel();
    labelVCoordZ.setText(bundle.getString("dlgCoordZ2"));
    labelVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordZ);
    labelVCoordZ.setBounds(10, 65, 65, 25);

    // field vertex coordinate Z
    fieldVCoordZ = new DecimalField();
    fieldVCoordZ.setText("0.0");
    if (state.isZLocked()) {
      fieldVCoordZ.setText("" + state.getZ());
    }
    fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordZ);
    fieldVCoordZ.setBounds(80, 65, 50, 25);

    // panel ray
    panelRay = new JPanel();
    panelRay.setLayout(null);
    panelRay.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSDRay"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelRay.setBounds(150, 5, 140, 50);
    getContentPane().add(panelRay);

    // label ray size
    labelRaySize = new JLabel();
    labelRaySize.setText(bundle.getString("dlgDFSDRay"));
    labelRaySize.setFont(new Font("Arial", Font.PLAIN, 11));
    panelRay.add(labelRaySize);
    labelRaySize.setBounds(10, 15, 65, 25);

    // field ray size
    fieldRaySize = new DecimalField();
    fieldRaySize.setText("0.0");
    fieldRaySize.setFont(new Font("Arial", Font.PLAIN, 11));
    panelRay.add(fieldRaySize);
    fieldRaySize.setBounds(80, 15, 50, 25);

    // panel orientation
    panelZOrientation = new JPanel();
    panelZOrientation.setLayout(null);
    panelZOrientation.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSDOrientation"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelZOrientation.setBounds(150, 55, 140, 60);
    getContentPane().add(panelZOrientation);

    // radio button Z positive
    zPositive = new JRadioButton();
    zPositive.setText(bundle.getString("dlgDFSDZPositive"));
    zPositive.setFont(new Font("Arial", Font.PLAIN, 11));
    zPositive.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    zPositive.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (zPositive.isSelected()) {
          zNegative.setSelected(false);
        } else if (!zPositive.isSelected()) {
          zNegative.setSelected(true);
        }
      }
    });
    zPositive.setMargin(new Insets(0, 0, 0, 0));
    panelZOrientation.add(zPositive);
    zPositive.setBounds(5, 15, 130, 20);

    // radio button Z negative
    zNegative = new JRadioButton();
    zNegative.setText(bundle.getString("dlgDFSDZNegative"));
    zNegative.setFont(new Font("Arial", Font.PLAIN, 11));
    zNegative.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    zNegative.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        if (zNegative.isSelected()) {
          zPositive.setSelected(false);
        } else if (!zNegative.isSelected()) {
          zPositive.setSelected(true);
        }
      }
    });
    zNegative.setMargin(new Insets(0, 0, 0, 0));
    panelZOrientation.add(zNegative);
    zNegative.setBounds(5, 35, 130, 20);

    // initial selection on "Z Positive"
    zPositive.setSelected(true);
    zNegative.setSelected(false);

    // panel angles
    panelAngles = new JPanel();
    panelAngles.setLayout(null);
    panelAngles.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSDDim"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelAngles.setBounds(5, 115, 285, 50);
    getContentPane().add(panelAngles);

    // label horizontal angle
    labelAngleHor = new JLabel();
    labelAngleHor.setText(bundle.getString("dlgDFSDHor"));
    labelAngleHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAngles.add(labelAngleHor);
    labelAngleHor.setBounds(10, 17, 65, 25);

    // field horizontal angle
    fieldAngleHor = new DecimalField();
    fieldAngleHor.setText("0.0");
    fieldAngleHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAngles.add(fieldAngleHor);
    fieldAngleHor.setBounds(80, 17, 50, 25);

    // label vertical angle
    labelAngleVer = new JLabel();
    labelAngleVer.setText(bundle.getString("dlgDFSDVer"));
    labelAngleVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAngles.add(labelAngleVer);
    labelAngleVer.setBounds(155, 17, 65, 25);

    // field vertical angle
    fieldAngleVer = new DecimalField();
    fieldAngleVer.setText("0.0");
    fieldAngleVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelAngles.add(fieldAngleVer);
    fieldAngleVer.setBounds(225, 17, 50, 25);

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFSDSub"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(5, 170, 285, 50);
    getContentPane().add(panelSubdivisions);

    // label subdivisions (tropics)
    labelSubTropic = new JLabel();
    labelSubTropic.setText(bundle.getString("dlgDFSDTrop"));
    labelSubTropic.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubTropic);
    labelSubTropic.setBounds(10, 17, 65, 25);

    // field subdivisions (tropics)
    fieldSubTropic = new DecimalField();
    fieldSubTropic.setText("1");
    fieldSubTropic.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubTropic);
    fieldSubTropic.setBounds(80, 17, 50, 25);

    // label subdivisions (meridians)
    labelSubMeridian = new JLabel();
    labelSubMeridian.setText(bundle.getString("dlgDFSDMeridian"));
    labelSubMeridian.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubMeridian);
    labelSubMeridian.setBounds(155, 17, 65, 25);

    // field subdivisions (meridians)
    fieldSubMeridian = new DecimalField();
    fieldSubMeridian.setText("4");
    fieldSubMeridian.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubMeridian);
    fieldSubMeridian.setBounds(225, 17, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(35, 230, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        boolean ac = false;

        try {
          x = Double.parseDouble(fieldVCoordX.getText());
          y = Double.parseDouble(fieldVCoordY.getText());
          z = Double.parseDouble(fieldVCoordZ.getText());
          ray = Double.parseDouble(fieldRaySize.getText());
          angleHor = Double.parseDouble(fieldAngleHor.getText());
          angleVer = Double.parseDouble(fieldAngleVer.getText());
          subTropic = Integer.parseInt(fieldSubTropic.getText());
          subMeridian = Integer.parseInt(fieldSubMeridian.getText());

          vCoords = new IPoint3d(x, y, z);
          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }

        if ((ac) & (subTropic >= 1) & (subMeridian >= 3) & (ray > 0) & (angleHor > 0) & (angleHor <= 360)
            & (angleVer > 0) & (angleVer <= 90)) {
          create();
          clearAll();
          repaintAll();
        } else {
          JOptionPane.showMessageDialog(
              intFrame, bundle.getString("dlgDFSDError2") + bundle.getString("dlgDFSDError3")
                  + bundle.getString("dlgDFSDError4") + bundle.getString("dlgDFSDError5"),
              bundle.getString("dlgDFSDError1"), 2);
        }
      }
    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(180, 230, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        clearAll();
        close();
      }
    });

    // warnings
    warning = new JLabel();
    warning.setText(bundle.getString("dlgDSDWMsg"));
    warning.setFont(new Font("Arial", Font.ITALIC, 9));
    getContentPane().add(warning);
    warning.setBounds(5, 255, 300, 25);

  } // end of initComponents

  /**
   * This method creates the dome.
   */
  private void create() {

    // erases the geometry
    dataStructure.getVerticesList().clear();
    dataStructure.getEdgesList().clear();
    dataStructure.getFacesList().clear();

    controller.getSelectedVerticesList().clear();
    controller.getSelectedEdgesList().clear();
    controller.getSelectedFacesList().clear();

    int coefZ;

    if (zPositive.isSelected()) {
      coefZ = 1;
    } else {
      coefZ = -1;
    }

    ConstructVertex opMV = new ConstructVertex(dataStructure);

    // Creates the dome
    double dangV = (Math.toRadians(angleVer)) / (subTropic);
    double auxDangV = dangV;
    double dangH = (Math.toRadians(angleHor)) / subMeridian;
    double auxDangH = dangH;
    double x = vCoords.getX();
    double y = vCoords.getY();
    double z = vCoords.getZ();

    dangV = dangV * subTropic;
    dangH = dangH * subMeridian;
    dangV = 0;
    dangH = 0;

    for (int i = 1; i <= subTropic; i++) {
      for (int j = 1; j <= subMeridian; j++) {
        ConstructEdge opME = new ConstructEdge(dataStructure);
        IPoint3d p1 = new IPoint3d(x + ray * Math.cos(dangV + auxDangV) * Math.cos(dangH),
            y + ray * Math.cos(dangV + auxDangV) * Math.sin(dangH), z + coefZ * ray * Math.sin(dangV + auxDangV));
        IPoint3d p2 = new IPoint3d(x + ray * Math.cos(dangV) * Math.cos(dangH),
            y + ray * Math.cos(dangV) * Math.sin(dangH), z + coefZ * ray * Math.sin(dangV));
        IPoint3d p3 = new IPoint3d(x + ray * Math.cos(dangV) * Math.cos(dangH + auxDangH),
            y + ray * Math.cos(dangV) * Math.sin(dangH + auxDangH), z + coefZ * ray * Math.sin(dangV));
        IPoint3d p4 = new IPoint3d(x + ray * Math.cos(dangV + auxDangV) * Math.cos(dangH + auxDangH),
            y + ray * Math.cos(dangV + auxDangV) * Math.sin(dangH + auxDangH),
            z + coefZ * ray * Math.sin(dangV + auxDangV));

        if ((angleVer == 90) & (i == subTropic)) {
          p1 = new IPoint3d(x, y, coefZ * ray);
          p4 = p1;
        }
        // Create the vertices
        LinkedList<Vertex> vList = new LinkedList<Vertex>();

        if (angleHor == 360) {
          if (j == subMeridian) {
            p3 = new IPoint3d(x + ray * Math.cos(dangV), y, z + coefZ * ray * Math.sin(dangV));
            p4 = new IPoint3d(x + ray * Math.cos(dangV + auxDangV), y, z + coefZ * ray * Math.sin(dangV + auxDangV));
          }
        }

        if ((i == 1) & (j == 1)) {

          if (dataStructure.getVerticesList().size() == 0) {
            InitHEDS opMVFS = new InitHEDS(dataStructure);
            opMVFS.addVertex(p1);
          } else {
            if (dataStructure.getFacesList().size() != 0) {
              if ((dataStructure.getFacesList().getFirst().getId()) == null) {
                dataStructure.getFacesList().removeFirst();
              }
            }
          }
          if (dataStructure.verifyVertex(p1)) {
            opMV.addVertex(p1);
          }
          vList.add(dataStructure.getVertex(p1));

          if (dataStructure.getFacesList().size() != 0) {
            if ((dataStructure.getFacesList().getFirst().getId()) == null) {
              dataStructure.getFacesList().removeFirst();
            }
          }

          opMV.addVertex(p2);
          vList.add(dataStructure.getVerticesList().getLast());

          opMV.addVertex(p3);
          vList.add(dataStructure.getVerticesList().getLast());

          opMV.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());
        }

        if ((i == 1) & (j > 1)) {

          vList.add(dataStructure.getVertex(p1));

          vList.add(dataStructure.getVertex(p2));

          if ((j == subMeridian) & (angleHor == 360)) {
            vList.add(dataStructure.getVertex(p3));
          } else {
            opMV.addVertex(p3);
            vList.add(dataStructure.getVerticesList().getLast());
          }

          if ((j == subMeridian) & (angleHor == 360)) {
            vList.add(dataStructure.getVertex(p4));
          } else {
            opMV.addVertex(p4);
            vList.add(dataStructure.getVerticesList().getLast());
          }
        }

        if ((i > 1) & (j == 1)) {

          opMV.addVertex(p1);
          vList.add(dataStructure.getVerticesList().getLast());

          vList.add(dataStructure.getVertex(p2));

          vList.add(dataStructure.getVertex(p3));

          if (!((angleVer == 90) & (i == subTropic))) {
            opMV.addVertex(p4);
            vList.add(dataStructure.getVerticesList().getLast());
          } else {
            vList.add(dataStructure.getVertex(p4));
          }
        }

        if ((i > 1) & (j > 1)) {

          vList.add(dataStructure.getVertex(p1));

          vList.add(dataStructure.getVertex(p2));

          vList.add(dataStructure.getVertex(p3));

          if (((angleVer == 90) & (i == subTropic)) || ((angleHor == 360) & (j == subMeridian))) {
            vList.add(dataStructure.getVertex(p4));
          } else {
            opMV.addVertex(p4);
            vList.add(dataStructure.getVerticesList().getLast());
          }
        }

        // Create the edges
        if ((i == 1) & (j == 1)) {
          opME.addEdge(vList.get(0), vList.get(1));

          opME.addEdge(vList.get(1), vList.get(2));

          opME.addEdge(vList.get(2), vList.get(3));

          opME.addEdge(vList.get(3), vList.get(0));
        }

        if ((i == 1) & (j > 1)) {
          opME.addEdge(vList.get(1), vList.get(2));

          if (!((angleHor == 360) & (j == subMeridian))) {
            opME.addEdge(vList.get(2), vList.get(3));
          }

          opME.addEdge(vList.get(3), vList.get(0));
        }

        if ((i > 1) & (j == 1)) {
          opME.addEdge(vList.get(0), vList.get(1));

          opME.addEdge(vList.get(2), vList.get(3));

          if (!((angleVer == 90) & (i == subTropic))) {
            opME.addEdge(vList.get(3), vList.get(0));
          }
        }

        if ((i > 1) & (j > 1)) {

          if (!((angleHor == 360) & (j == subMeridian))) {
            opME.addEdge(vList.get(2), vList.get(3));
          }

          if (!((angleVer == 90) & (i == subTropic))) {
            opME.addEdge(vList.get(3), vList.get(0));
          }
        }
        dangH = dangH + auxDangH;
      }
      dangH = 0;
      dangV = dangV + auxDangV;
    }

    controller.setModel(dataStructure);
    da.recompose();
    da.display();
  } // end of create

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

  /**
   * Clears the initial variables.
   */
  private void clearAll() {
    vCoords = null;
    subTropic = -1;
    subMeridian = 0;
  }

  /**
   * Clears and repaints all fields.
   */
  private void repaintAll() {
    fieldVCoordX.setText("0.0");
    fieldVCoordY.setText("0.0");
    fieldVCoordZ.setText("0.0");
    fieldRaySize.setText("0.0");

    fieldVCoordX.repaint();
    fieldVCoordY.repaint();
    fieldVCoordZ.repaint();
    fieldRaySize.repaint();

    fieldAngleHor.setText("0.0");
    fieldAngleVer.setText("0.0");
    fieldSubTropic.setText("1");
    fieldSubMeridian.setText("4");

    fieldAngleHor.repaint();
    fieldAngleVer.repaint();
    fieldSubTropic.repaint();
    fieldSubMeridian.repaint();

    zPositive.setSelected(true);
    zNegative.setSelected(false);

  }

}