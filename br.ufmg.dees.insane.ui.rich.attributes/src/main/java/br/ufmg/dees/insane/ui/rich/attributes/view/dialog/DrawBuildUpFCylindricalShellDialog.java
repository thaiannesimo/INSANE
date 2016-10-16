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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.InitHEDS;
import br.ufmg.dees.insane.parser.combinations.FramedStaticLinearAnalysis;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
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
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to create a predefined Framed Cylindrical Shell.
 * 
 * @author Rodrigo Aragao
 * @since 10 October 2012
 */

public class DrawBuildUpFCylindricalShellDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;
  // labels
  private JLabel labelVCoordX;
  private JLabel labelVCoordY;
  private JLabel labelVCoordZ;
  private JLabel labelSize;
  private JLabel labelAngle;
  private JLabel labelRay;
  private JLabel labelSubHor;
  private JLabel labelSubVer;

  // fields
  private DecimalField fieldVCoordX;
  private DecimalField fieldVCoordY;
  private DecimalField fieldVCoordZ;
  private DecimalField fieldSize;
  private DecimalField fieldAngle;
  private DecimalField fieldRay;
  private DecimalField fieldSubHor;
  private DecimalField fieldSubVer;

  // buttons
  private JButton okButton;
  private JButton closeButton;

  // panels
  private JPanel panelVertex;
  private JPanel panelSubdivisions;
  private JPanel panelDim;

  private InsaneInterface owner;
  private HalfEdgeDataStructure dataStructure;
  private ResourceBundle bundle;

  private int subHor;
  private int subVer;
  private double x, y, z;
  private double size, angle, ray;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   */
  public DrawBuildUpFCylindricalShellDialog(InsaneInterface parent) {
    this.owner = parent;
    this.dataStructure = new HalfEdgeDataStructure();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJOGL");
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   * 
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    Dimension dim = new Dimension(320, 240);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    this.setResizable(false);
    this.setTitle(bundle.getString("dlgDFCYSTitle"));
    this.setLocationRelativeTo(this.owner.getOwner()); /// CONFERIR
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    getContentPane().setLayout(null);

    // panel vertex
    panelVertex = new JPanel();
    panelVertex.setLayout(null);
    panelVertex.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFCYSVertex"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    panelVertex.setBounds(5, 5, 140, 100);
    getContentPane().add(panelVertex);

    // label vertex coordinate X
    labelVCoordX = new JLabel();
    labelVCoordX.setText(bundle.getString("dlgCoordX2"));
    labelVCoordX.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(labelVCoordX);
    labelVCoordX.setBounds(10, 15, 65, 25);

    // field vertex coordinate X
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
    fieldVCoordZ.setFont(new Font("Arial", Font.PLAIN, 11));
    panelVertex.add(fieldVCoordZ);
    fieldVCoordZ.setBounds(80, 65, 50, 25);

    // panel dimensions
    panelDim = new JPanel();
    panelDim.setLayout(null);
    panelDim.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgDFCYSDim"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
        new Font("Arial", 0, 11)));
    panelDim.setBounds(150, 5, 160, 100);
    getContentPane().add(panelDim);

    // label size
    labelSize = new JLabel();
    labelSize.setText(bundle.getString("dlgDFCYSSize"));
    labelSize.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(labelSize);
    labelSize.setBounds(10, 15, 85, 25);

    // field size
    fieldSize = new DecimalField();
    fieldSize.setText("0.0");
    fieldSize.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(fieldSize);
    fieldSize.setBounds(100, 15, 50, 25);

    // label angle
    labelAngle = new JLabel();
    labelAngle.setText(bundle.getString("dlgDFCYSAngle"));
    labelAngle.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(labelAngle);
    labelAngle.setBounds(10, 40, 75, 25);

    // field angle
    fieldAngle = new DecimalField();
    fieldAngle.setText("0.0");
    fieldAngle.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(fieldAngle);
    fieldAngle.setBounds(100, 40, 50, 25);

    // label ray
    labelRay = new JLabel();
    labelRay.setText(bundle.getString("dlgDFCYSRay"));
    labelRay.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(labelRay);
    labelRay.setBounds(10, 65, 65, 25);

    // field ray
    fieldRay = new DecimalField();
    fieldRay.setText("0.0");
    fieldRay.setFont(new Font("Arial", Font.PLAIN, 11));
    panelDim.add(fieldRay);
    fieldRay.setBounds(100, 65, 50, 25);

    // panel subdivisions
    panelSubdivisions = new JPanel();
    panelSubdivisions.setLayout(null);
    panelSubdivisions.setBorder(BorderFactory.createTitledBorder(null,
        bundle.getString("dlgDFCYSSubdivisions"), TitledBorder.DEFAULT_JUSTIFICATION,
        TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    panelSubdivisions.setBounds(5, 105, 305, 50);
    getContentPane().add(panelSubdivisions);

    // label subdivisions (horizontal)
    labelSubHor = new JLabel();
    labelSubHor.setText(bundle.getString("dlgDFCYSSubHor"));
    labelSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubHor);
    labelSubHor.setBounds(10, 17, 65, 25);

    // field subdivisions (horizontal)
    fieldSubHor = new DecimalField();
    fieldSubHor.setText("1");
    fieldSubHor.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubHor);
    fieldSubHor.setBounds(80, 17, 50, 25);

    // label subdivisions (vertical)
    labelSubVer = new JLabel();
    labelSubVer.setText(bundle.getString("dlgDFCYSSubVer"));
    labelSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(labelSubVer);
    labelSubVer.setBounds(180, 17, 65, 25);

    // field subdivisions (vertical)
    fieldSubVer = new DecimalField();
    fieldSubVer.setText("1");
    fieldSubVer.setFont(new Font("Arial", Font.PLAIN, 11));
    panelSubdivisions.add(fieldSubVer);
    fieldSubVer.setBounds(245, 17, 50, 25);

    // ok button
    okButton = new JButton();
    okButton.setText("OK");
    okButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(okButton);
    okButton.setBounds(45, 163, 80, 25);
    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent e) {
        boolean ac = false;

        try {
          x = Double.parseDouble(fieldVCoordX.getText());
          y = Double.parseDouble(fieldVCoordY.getText());
          z = Double.parseDouble(fieldVCoordZ.getText());
          size = Double.parseDouble(fieldSize.getText());
          ray = Double.parseDouble(fieldRay.getText());
          subHor = Integer.parseInt(fieldSubHor.getText());
          subVer = Integer.parseInt(fieldSubVer.getText());
          angle = Double.parseDouble(fieldAngle.getText());

          ac = true;
        } catch (NumberFormatException nfe) {
          ac = false;
        }

        while ((angle > 360) || (angle < -360)) {
          if (angle > 360) {
            angle = angle - 360;
          }
          if (angle < -360) {
            angle = angle + 360;
          }
        }

        if ((ac) & (size > 0) & (subHor >= 1) & (subVer >= 1) & (angle != 0)) {
          create();
          initAttributtes();
        } else {
          JOptionPane.showMessageDialog(owner, bundle.getString("dlgDFCYSError1")
              + bundle.getString("dlgDFCYSError2") + bundle.getString("dlgDFCYSError3"),
              bundle.getString("dlgDFCYSError"), 2);
        }

      }

    });
    getRootPane().setDefaultButton(okButton);

    // close button
    closeButton = new JButton();
    closeButton.setText(bundle.getString("dlgClose"));
    closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
    getContentPane().add(closeButton);
    closeButton.setBounds(190, 163, 80, 25);
    closeButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

  } // end of initComponents

  /**
   * The method disposes this dialog.
   */
  private void close() {
    this.dispose();
  }

  /**
   * This method creates the shell.
   */
  private void create() {

    // Creates the cylinder
    double dangle = (Math.toRadians(angle)) / subVer;
    double dy = 0;

    dy = size / subHor;

    ConstructEdge opME = new ConstructEdge(dataStructure);
    for (int i = 1; i <= subHor; i++) {
      for (int j = 1; j <= subVer; j++) {
        LinkedList<Vertex> vList = new LinkedList<Vertex>();
        IPoint3d p1 = new IPoint3d();
        IPoint3d p2 = new IPoint3d();
        IPoint3d p3 = new IPoint3d();
        IPoint3d p4 = new IPoint3d();

        // create the vertices
        p1 = new IPoint3d(x + dy * (i - 1), y + ray * Math.sin(dangle * (j - 1)),
            z + ray * Math.cos(dangle * (j - 1)));
        p3 = new IPoint3d(x + dy * (i), y + ray * Math.sin(dangle * (j)),
            z + ray * Math.cos(dangle * (j)));
        p2 = new IPoint3d(p1.getX(), p3.getY(), p3.getZ());
        p4 = new IPoint3d(p3.getX(), p1.getY(), p1.getZ());

        if (((angle == 360) || (angle == -360)) & (j == subVer)) {
          p2 = new IPoint3d(x + dy * (i - 1), y, z + ray);
          p3 = new IPoint3d(x + dy * (i), y, z + ray);
        }

        InitHEDS opMVFS = new InitHEDS(dataStructure);

        if ((j == 1) & (i == 1)) {
          opMVFS.addVertex(p1);
          vList.add(dataStructure.getVerticesList().getLast());

          opMVFS.addVertex(p2);
          vList.add(dataStructure.getVerticesList().getLast());

          opMVFS.addVertex(p3);
          vList.add(dataStructure.getVerticesList().getLast());

          opMVFS.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());

          opME.addEdge(vList.get(0), vList.get(1));
          opME.addEdge(vList.get(1), vList.get(2));
          opME.addEdge(vList.get(2), vList.get(3));
          opME.addEdge(vList.get(3), vList.get(0));

        }

        if ((i == 1) & (j > 1)) {
          vList.add(dataStructure.getVertex(p1));

          if ((j == subVer) & ((angle == 360) || (angle == -360))) {
            vList.add(dataStructure.getVertex(p2));
            vList.add(dataStructure.getVertex(p3));
            opME.addEdge(vList.get(0), vList.get(1));
          } else {
            opMVFS.addVertex(p2);
            vList.add(dataStructure.getVerticesList().getLast());
            opMVFS.addVertex(p3);
            vList.add(dataStructure.getVerticesList().getLast());
            opME.addEdge(vList.get(0), vList.get(1));
            opME.addEdge(vList.get(1), vList.get(2));
          }

          vList.add(dataStructure.getVertex(p4));
          opME.addEdge(vList.get(2), vList.get(3));
        }

        if ((i > 1) & (j == 1)) {
          vList.add(dataStructure.getVertex(p1));
          vList.add(dataStructure.getVertex(p2));
          opMVFS.addVertex(p3);
          vList.add(dataStructure.getVerticesList().getLast());
          opMVFS.addVertex(p4);
          vList.add(dataStructure.getVerticesList().getLast());

          opME.addEdge(vList.get(1), vList.get(2));
          opME.addEdge(vList.get(2), vList.get(3));
          opME.addEdge(vList.get(3), vList.get(0));
        }

        if ((i > 1) & (j > 1)) {
          vList.add(dataStructure.getVertex(p1));
          vList.add(dataStructure.getVertex(p2));
          if ((j == subVer) & ((angle == 360) || (angle == -360))) {
            vList.add(dataStructure.getVertex(p3));
          } else {
            opMVFS.addVertex(p3);
            vList.add(dataStructure.getVerticesList().getLast());
            opME.addEdge(vList.get(1), vList.get(2));
          }
          vList.add(dataStructure.getVertex(p4));
          opME.addEdge(vList.get(2), vList.get(3));
        }

      }
    }
  } // end of create

  /** {@inheritDoc} */
  public void actionPerformed(ActionEvent e) {
    // TODO Auto-generated method stub

  }

  /**
   * This method opens the attributtes window.
   */
  public void initAttributtes() {

    GeneralInternalInterfaceAttributes intAtrFrame = new GeneralInternalInterfaceAttributes();

    FramedStaticLinearAnalysis combinable = new FramedStaticLinearAnalysis();
    combinable.setAnalysisModel("SpaceFrame");
    intAtrFrame.setCombinable(combinable);

    intAtrFrame.validate();

    dataStructure.getSolidsList();
    dataStructure.getVerticesList();
    dataStructure.getEdgesList();
    dataStructure.getFacesList();

    intAtrFrame.setModel(dataStructure);
    intAtrFrame.setInitialInterface();
    intAtrFrame.setTitle("Frame Cylindrical Shell" + dataStructure.getId());
    this.owner.addInternalFrame(intAtrFrame);
    this.owner.getItemSave().setVisible(true);
    this.owner.getItemSaveAs().setVisible(true);
    intAtrFrame.toFront();

    this.dispose();
  }

}