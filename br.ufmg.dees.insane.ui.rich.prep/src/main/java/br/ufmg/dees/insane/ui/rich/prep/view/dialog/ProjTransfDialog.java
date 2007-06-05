package br.ufmg.dees.insane.ui.rich.prep.view.dialog;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.ui.rich.prep.view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/03/2007
 */
public class ProjTransfDialog extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel paneMain = null;

	private JPanel panelProjections = null;
	private JPanel panelRotations = null;
	private JPanel panelTranslations = null;

	private JButton btnNW = null;
	private JButton btnZX = null;
	private JButton btnNE = null;
	private JButton btnMYZ = null;
	private JButton btnXY = null;
	private JButton btnYZ = null;
	private JButton btnSW = null;
	private JButton btnMZX = null;
	private JButton btnSE = null;
	
	private JButton btnRotMinusX = null;
	private JButton btnRotPlusX = null;
	private JButton btnRotMinusY = null;
	private JButton btnRotPlusY = null;
	private JButton btnRotMinusZ = null;
	private JButton btnRotPlusZ = null;
	
	private JButton btnLeft = null;
	private JButton btnRight = null;
	private JButton btnUp = null;
	private JButton btnDown = null;

	private JTextField txtfRotX = null;
	private JTextField txtfRotY = null;
	private JTextField txtfRotZ = null;
	private JTextField txtfTransH = null;
	private JTextField txtfTransV = null;
	
	private InternalInterfacePrep intFrame;
	private GeometricTransformation geoTransform;
	
	private String message;
	private int transfType;
	
//  ****************************************************************************	
	
	/** The default constructor. */
	public ProjTransfDialog(InternalInterfacePrep parent) {
		super();
		this.intFrame = parent;
		initialize();
	}

//  ****************************************************************************	
	/**
	 * This method initializes this
	 * 
	 * @return void
	 */
	private void initialize() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setTitle("View");
		this.setSize(230, 330);
		this.setMinimumSize(new Dimension(230, 330));
		this.setMaximumSize(new Dimension(230, 330));
		this.setResizable(false);
		this.setPreferredSize(new Dimension(230, 330));
		this.setContentPane(getPaneMain());
		this.setLocationRelativeTo(intFrame);
		this.setAlwaysOnTop(true);

	}

//  ****************************************************************************	
	/**
	 * This method initializes paneMain
	 * 
	 * @return javax.swing.JPanel
	 */
	private JPanel getPaneMain() {
		if (paneMain == null) {
			paneMain = new JPanel();
			paneMain.setLayout(new BorderLayout());
			paneMain.add(getPanelProjections(), BorderLayout.NORTH);
			paneMain.add(getPanelRotations(), BorderLayout.CENTER);
			paneMain.add(getPanelTranslations(), BorderLayout.SOUTH);
		}
		return paneMain;
	}

//  ****************************************************************************	
	/**
	 * This method initializes panelProjections	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelProjections() {
		if (panelProjections == null) {
			GridLayout gridLayout = new GridLayout();
			gridLayout.setRows(3);
			gridLayout.setHgap(3);
			gridLayout.setVgap(3);
			gridLayout.setColumns(3);
			panelProjections = new JPanel();
			panelProjections.setBorder(BorderFactory.createTitledBorder(null, "Projections", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
			panelProjections.setPreferredSize(new Dimension(100, 110));
			panelProjections.setLayout(gridLayout);
			panelProjections.add(getBtnNW(), null);
			panelProjections.add(getBtnZX(), null);
			panelProjections.add(getBtnNE(), null);
			panelProjections.add(getBtnMYZ(), null);
			panelProjections.add(getBtnXY(), null);
			panelProjections.add(getBtnYZ(), null);
			panelProjections.add(getBtnSW(), null);
			panelProjections.add(getBtnMZX(), null);
			panelProjections.add(getBtnSE(), null);
		}
		return panelProjections;
	}	

//  ****************************************************************************	
	/**
	 * This method initializes btnLeft	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnLeft() {
		if (btnLeft == null) {
			btnLeft = new JButton();
			btnLeft.setPreferredSize(new Dimension(30, 30));
			btnLeft.setText("Left");
			btnLeft.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ TranslationLeft();} });
		}
		return btnLeft;
	}	
	
	
	/**
	 * This method initializes btnRight	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRight() {
		if (btnRight == null) {
			btnRight = new JButton();
			btnRight.setPreferredSize(new Dimension(30, 30));
			btnRight.setText("Right");
			btnRight.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ TranslationRight();} });
		}
		return btnRight;
	}
	
	
	/**
	 * This method initializes btnUp	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getbtnUp() {
		if (btnUp == null) {
			btnUp = new JButton();
			btnUp.setPreferredSize(new Dimension(30, 30));
			btnUp.setText("Up");
			btnUp.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ TranslationUp();} });
		}
		return btnUp;
	}
	
	
	/**
	 * This method initializes btnDown	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnDown() {
		if (btnDown == null) {
			btnDown = new JButton();
			btnDown.setText("Down");
			btnDown.setPreferredSize(new Dimension(30, 30));
			btnDown.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ TranslationDown();} });
		}
		return btnDown;
	}
	
	
	/**
	 * This method initializes txtfTransH	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfTransH() {
		if (txtfTransH == null) {
			txtfTransH = new JTextField();
			txtfTransH.setPreferredSize(new Dimension(10, 10));
			txtfTransH.setHorizontalAlignment(JTextField.CENTER);
			txtfTransH.setText("1.0");
		}
		return txtfTransH;
	}
	
	/**
	 * This method initializes txtfTransV	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfTransV() {
		if (txtfTransV == null) {
			txtfTransV = new JTextField();
			txtfTransV.setPreferredSize(new Dimension(10, 10));
			txtfTransV.setHorizontalAlignment(JTextField.CENTER);
			txtfTransV.setText("1.0");
		}
		return txtfTransV;
	}	

//  ****************************************************************************
	/**
	 * This method initializes btnNW	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnNW() {
		if (btnNW == null) {
			btnNW = new JButton();
			btnNW.setPreferredSize(new Dimension(30, 30));
			btnNW.setText("NW");
			btnNW.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectNW();} }); 
		}
		return btnNW;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnZX	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnZX() {
		if (btnZX == null) {
			btnZX = new JButton();
			btnZX.setPreferredSize(new Dimension(30, 30));
			btnZX.setText("ZX");
			btnZX.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectZX();} }); 
		}
		return btnZX;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnNE	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnNE() {
		if (btnNE == null) {
			btnNE = new JButton();
			btnNE.setPreferredSize(new Dimension(30, 30));
			btnNE.setText("NE");
			btnNE.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectNE();} }); 
		}
		return btnNE;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnMYZ	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnMYZ() {
		if (btnMYZ == null) {
			btnMYZ = new JButton();
			btnMYZ.setPreferredSize(new Dimension(30, 30));
			btnMYZ.setText("-YZ");
			btnMYZ.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectMYZ();} }); 
		}
		return btnMYZ;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnXY	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnXY() {
		if (btnXY == null) {
			btnXY = new JButton();
			btnXY.setPreferredSize(new Dimension(30, 30));
			btnXY.setText("XY");
			btnXY.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectXY();} }); 
		}
		return btnXY;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnYZ	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnYZ() {
		if (btnYZ == null) {
			btnYZ = new JButton();
			btnYZ.setPreferredSize(new Dimension(30, 30));
			btnYZ.setText("YZ");
			btnYZ.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectYZ();} }); 
		}
		return btnYZ;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnSW	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnSW() {
		if (btnSW == null) {
			btnSW = new JButton();
			btnSW.setPreferredSize(new Dimension(30, 30));
			btnSW.setText("SW");
			btnSW.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectSW();} }); 
		}
		return btnSW;
	}

//  ****************************************************************************	
	/**
	 * This method initializes btnMZX	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnMZX() {
		if (btnMZX == null) {
			btnMZX = new JButton();
			btnMZX.setPreferredSize(new Dimension(30, 30));
			btnMZX.setText("-ZX");
			btnMZX.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectMXZ();} });
		}
		return btnMZX;
	}
	
//  ****************************************************************************
	/**
	 * This method initializes btnSE	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnSE() {
		if (btnSE == null) {
			btnSE = new JButton();
			btnSE.setPreferredSize(new Dimension(30, 30));
			btnSE.setText("SE");
			btnSE.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ projectSE();} }); 
		}
		return btnSE;
	}
	
//  ****************************************************************************	
	/**
	 * This method initializes panelTranslations	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelTranslations() {
		if (panelTranslations == null) {
			GridLayout gridLayout2 = new GridLayout();
			gridLayout2.setRows(2);
			gridLayout2.setHgap(3);
			gridLayout2.setVgap(3);
			gridLayout2.setColumns(3);
			panelTranslations = new JPanel();
			panelTranslations.setBorder(BorderFactory.createTitledBorder(null, "Translation", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
			panelTranslations.setPreferredSize(new Dimension(100, 80));
			panelTranslations.setLayout(gridLayout2);
			panelTranslations.add(getBtnLeft(), null);
			panelTranslations.add(getBtnRight(), null);
			panelTranslations.add(getTxtfTransH(), null);
			panelTranslations.add(getbtnUp(), null);
			panelTranslations.add(getBtnDown(), null);
			panelTranslations.add(getTxtfTransV(), null);
		}
		return panelTranslations;
	}	

//  ****************************************************************************
	/**
	 * This method initializes panelRotations	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelRotations() {
		if (panelRotations == null) {
			GridLayout gridLayout1 = new GridLayout();
			gridLayout1.setRows(3);
			gridLayout1.setVgap(3);
			gridLayout1.setHgap(3);
			gridLayout1.setColumns(3);
			panelRotations = new JPanel();
			panelRotations.setBorder(BorderFactory.createTitledBorder(null, "Rotations", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
			panelRotations.setPreferredSize(new Dimension(100, 120));
			panelRotations.setLayout(gridLayout1);
			panelRotations.add(getBtnRotMinusX(), null);
			panelRotations.add(getBtnRotPlusX(), null);
			panelRotations.add(getTxtfRotX(), null);
			panelRotations.add(getBtnRotMinusY(), null);
			panelRotations.add(getBtnRotPlusY(), null);
			panelRotations.add(getTxtfRotY(), null);
			panelRotations.add(getBtnRotPlusZ(), null);
			panelRotations.add(getBtnRotMinusZ(), null);
			panelRotations.add(getTxtfRotZ(), null);
		}
		return panelRotations;
	}

//  ****************************************************************************
	/**
	 * This method initializes btnRotPlusX	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotPlusX() {
		if (btnRotPlusX == null) {
			btnRotPlusX = new JButton();
			btnRotPlusX.setText("+ X");
			btnRotPlusX.setPreferredSize(new Dimension(30, 30));
			btnRotPlusX.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInX(1);} });
		}
		return btnRotPlusX;
	}	

//  ****************************************************************************	
	/**
	 * This method initializes btnRotMinusX	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotMinusX() {
		if (btnRotMinusX == null) {
			btnRotMinusX = new JButton();
			btnRotMinusX.setText("- X");
			btnRotMinusX.setPreferredSize(new Dimension(30, 30));
			btnRotMinusX.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInX(-1);} });
		}
		return btnRotMinusX;
	}
	
//  ****************************************************************************
	
	/**
	 * This method initializes btnRotPlusY	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotPlusY() {
		if (btnRotPlusY == null) {
			btnRotPlusY = new JButton();
			btnRotPlusY.setPreferredSize(new Dimension(30, 30));
			btnRotPlusY.setText("+ Y");
			btnRotPlusY.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInY(1);} });
		}
		return btnRotPlusY;
	}
	
//  ****************************************************************************
	/**
	 * This method initializes btnRotMinusY	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotMinusY() {
		if (btnRotMinusY == null) {
			btnRotMinusY = new JButton();
			btnRotMinusY.setPreferredSize(new Dimension(30, 30));
			btnRotMinusY.setText("- Y");
			btnRotMinusY.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInY(-1);} });
		}
		return btnRotMinusY;
	}

//  ****************************************************************************	
	
	/**
	 * This method initializes btnRotPlusZ	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotPlusZ() {
		if (btnRotPlusZ == null) {
			btnRotPlusZ = new JButton();
			btnRotPlusZ.setPreferredSize(new Dimension(30, 30));
			btnRotPlusZ.setText("- Z");
			btnRotPlusZ.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInZ(-1);} });
		}
		return btnRotPlusZ;
	}
	

	/**
	 * This method initializes btnRotMinusZ	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnRotMinusZ() {
		if (btnRotMinusZ == null) {
			btnRotMinusZ = new JButton();
			btnRotMinusZ.setPreferredSize(new Dimension(30, 30));
			btnRotMinusZ.setText("+ Z");
			btnRotMinusZ.addActionListener(new ActionListener(){
				public void actionPerformed(ActionEvent event)
				{ RotateInZ(1);} });
		}
		return btnRotMinusZ;
	}	

//  ****************************************************************************
	/**
	 * This method initializes txtfRotX	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfRotX() {
		if (txtfRotX == null) {
			txtfRotX = new JTextField();
			txtfRotX.setPreferredSize(new Dimension(30, 30));
			txtfRotX.setHorizontalAlignment(JTextField.CENTER);
			txtfRotX.setText("5");
		}
		return txtfRotX;
	}

	/**
	 * This method initializes txtfRotZ	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfRotZ() {
		if (txtfRotZ == null) {
			txtfRotZ = new JTextField();
			txtfRotZ.setPreferredSize(new Dimension(30, 30));
			txtfRotZ.setHorizontalAlignment(JTextField.CENTER);
			txtfRotZ.setText("5");
		}
		return txtfRotZ;
	}

	/**
	 * This method initializes txtfRotY	
	 * 	
	 * @return javax.swing.JTextField	
	 */
	private JTextField getTxtfRotY() {
		if (txtfRotY == null) {
			txtfRotY = new JTextField();
			txtfRotY.setPreferredSize(new Dimension(30, 30));
			txtfRotY.setHorizontalAlignment(JTextField.CENTER);
			txtfRotY.setText("5");
		}
		return txtfRotY;
	}
	
//  ****************************************************************************
//  Projections
// 	****************************************************************************
	
	private void projectXY()
	{	
		this.transfType = 0;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(0,0));
		message = " Last transform: Projection [ XY ].";
    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(message);
		intFrame.getView().getController().compose();
    	intFrame.getView().getDrawingArea().setZoom(intFrame.getView().getViewState().getLimits());
    	intFrame.getView().getDrawingArea().repaint();
	}
	
	
	private void projectZX()
	{	
		this.transfType = 1;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(0,0));
		geoTransform.addTransformation(new RotationInX(90));
		message = " Last transform: Projection [ XZ ].";
		updateView();		
	}
	
	
	private void projectYZ()
	{	
		this.transfType = 3;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(0,0));
		geoTransform.addTransformation(new RotationInY(90));
		message = " Last transform: Projection [ YZ ].";
		updateView();	
	}	
	
	
	private void projectMYZ()
	{	
		this.transfType = 4;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(0,0));
		geoTransform.addTransformation(new RotationInY(-90));
		message = " Last transform: Projection [ -YZ ].";
		updateView();	
	}
	
	
	private void projectMXZ()
	{	
		this.transfType = 5;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(0,0));
		geoTransform.addTransformation(new RotationInX(-90));
		message = " Last transform: Projection [ -XZ ].";
		updateView();	
	}	
	
	
	private void projectNE()
	{
		this.transfType = 6;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new RotationInY(-45));
		geoTransform.addTransformation(new Axonometric(-45,35.26));
    	message = " Last transform: Projection [ NE ].";
    	updateView();
	}
	
	
	private void projectNW()
	{
		this.transfType = 7;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new RotationInY(45));
		geoTransform.addTransformation(new Axonometric(45,35.26));
		message = " Last transform: Projection [ NW ].";
    	updateView();
	}	
	
	
	private void projectSE()
	{
		this.transfType = 8;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(-45,35.26));
		message = " Last transform: Projection [ SE ].";
    	updateView();
	}
	
	
	private void projectSW()
	{
		this.transfType = 9;
		this.getCurrentFrame();
		geoTransform.clearTransformation();
		geoTransform.addTransformation(new Axonometric(45,35.26));
		message = " Last transform: Projection [ SW ].";
    	updateView();
	}
	
	
//  ****************************************************************************
//   Rotations
// 	****************************************************************************
	
	private void RotateInX(int cod)
	{
		this.transfType = 10;
		this.getCurrentFrame();
		double angle = cod * Double.valueOf(txtfRotX.getText());
        geoTransform.addTransformation(new RotationInX(angle));
        message = " Last transform: Rotation in X axis.";
        updateView();
	}
	
	
	private void RotateInY(int cod)
	{
		this.transfType = 11;
		this.getCurrentFrame();
		double angle = cod * Double.valueOf(txtfRotY.getText());
        geoTransform.addTransformation(new RotationInY(angle));
        message = " Last transform: Rotation in Y axis.";
        updateView();
	}
	
	
	private void RotateInZ(int cod)
	{
		this.transfType = 12;
		this.getCurrentFrame();
		double angle = cod * Double.valueOf(txtfRotZ.getText());
        geoTransform.addTransformation(new RotationInZ(angle));
        message = " Last transform: Rotation in Z axis.";
        updateView();
	}
	
	
//  ****************************************************************************
//  Translations
//	****************************************************************************
	
	private void TranslationRight()
	{
		this.transfType = 0;
		this.getCurrentFrame();
		double Th = Double.valueOf(txtfTransH.getText());
		
		Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
		intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX()-Th,ret.getY(),ret.getWidth()-Th,ret.getHeight()));
		intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX()-Th,ret.getY(),ret.getWidth()-Th,ret.getHeight()));
        intFrame.getView().getDrawingArea().repaint();
	
	}
	
	private void TranslationLeft()
	{
		this.transfType = 0;
		this.getCurrentFrame();
		double Th = Double.valueOf(txtfTransH.getText());
		
		Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
		intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX()+Th,ret.getY(),ret.getWidth()+Th,ret.getHeight()));
		intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX()+Th,ret.getY(),ret.getWidth()+Th,ret.getHeight()));
        intFrame.getView().getDrawingArea().repaint();
	}
	
	private void TranslationUp()
	{
		this.transfType = 0;
		this.getCurrentFrame();
		double Tv = Double.valueOf(txtfTransV.getText());
		Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
		intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX(),ret.getY()-Tv,ret.getWidth(),ret.getHeight()-Tv));
		intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX(),ret.getY()-Tv,ret.getWidth(),ret.getHeight()-Tv));
        intFrame.getView().getDrawingArea().repaint();
	}
	
	private void TranslationDown()
	{
		this.transfType = 0;
		this.getCurrentFrame();
		double Tv = Double.valueOf(txtfTransV.getText());
		Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
		intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX(),ret.getY()+Tv,ret.getWidth(),ret.getHeight()+Tv));
		intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX(),ret.getY()+Tv,ret.getWidth(),ret.getHeight()+Tv));
        intFrame.getView().getDrawingArea().repaint();
	}
	
// 	****************************************************************************
	
	private void updateView()
	{
    	intFrame.getView().getController().compose();
    	intFrame.getView().getController().fit();
    	((PrepViewState)intFrame.getView().getViewState()).setIdLastTransform(message);
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(message);
	}	
	
	
	private InternalInterface getCurrentFrame()
	{
		geoTransform = ((PrepViewState)intFrame.getView().getViewState()).getGeoTransformViewState().getGeoTransform();
		
		if (this.transfType == 0)
		{
			intFrame.getView().getViewState().setSnap(true);
    		intFrame.getView().getDrawingArea().setSnap(true);
        	intFrame.getView().getViewState().setGrid(true);
        	intFrame.getView().getDrawingArea().setGrid(true);
		}
		else
		{
			intFrame.getView().getViewState().setSnap(false);
    		intFrame.getView().getDrawingArea().setSnap(false);
        	intFrame.getView().getViewState().setGrid(false);
        	intFrame.getView().getDrawingArea().setGrid(false);
		}
		
		((InsaneInterface)intFrame.getOwner()).getStatusBar().setStateButtons();
		return intFrame;
	}
	
//  ****************************************************************************	
}//  @jve:decl-index=0:visual-constraint="115,11"
