/**
 * Criado em 14/07/2005
 * Revisado em 20/04/2007
 * @author Reginaldo Lopes Ferreira
 */

package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * A dialog to set the colors.  <br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 01/06/2007
 * @version 05/10/2007
 */
public class ColorsSettingsDialog extends JDialog implements ActionListener{    
        
//-----------------------------------------------------------------------------
// Campos
//-----------------------------------------------------------------------------

	private static final long serialVersionUID = 1L;
    private JButton btn_Close;
    private Container container;
    private InsaneInterface frame;
    private InternalInterfacePrep intFrame;
    private ResourceBundle bundle;
    private PrepViewState state;
    private String dlgColorTitle;
    private JButton btn_ColorV, btn_ColorE, btn_ColorF, btn_ColorFid, btn_ColorGrid, 
                    btn_ColorDA, btn_ColorCtrl ;
    
//-----------------------------------------------------------------------------
//  Construtor
//-----------------------------------------------------------------------------
    
    /** The default Constructor. */
    public ColorsSettingsDialog(JInternalFrame parent)
    {
    	this.intFrame = (InternalInterfacePrep)parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
        this.setTitle(bundle.getString("dlgColors_msg1"));
        dlgColorTitle = bundle.getString("dlgColors_msg2");
        
        initialize(); 
        
        this.setDimensionComponent(this, new Dimension(280,325));
      	this.setLocationRelativeTo(this.intFrame.getOwner());
      	this.setResizable(false);
        this.setVisible(true);  
        this.validate();
    }
    
//  ****************************************************************************     
        
    /** Initializes the components of the dialog. */
    public void initialize()
    {   
        //----------------------------------------------------------------------
        // Button
        Dimension dimButtons = new Dimension(85,25);
        
        btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(btn_Close, dimButtons);
        btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(btn_Close);
        
        
        Dimension dimBtnColors = new Dimension(100,25);
        
        btn_ColorV = new JButton();
        btn_ColorV.setBackground(state.getVertexVisualizable().getColor());
        this.setDimensionComponent(btn_ColorV, dimBtnColors);
        btn_ColorV.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorV.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorV.getBackground()));
            	state.getVertexVisualizable().setColor(btn_ColorV.getBackground());
            	state.getVertexVisualizable().setLabelColor(btn_ColorV.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } );
        
        btn_ColorCtrl = new JButton();
        btn_ColorCtrl.setBackground(state.getVertexVisualizable().getCtrlPointsColor());
        this.setDimensionComponent(btn_ColorCtrl, dimBtnColors);
        btn_ColorCtrl.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorCtrl.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorCtrl.getBackground()));
            	state.getVertexVisualizable().setCtrlPointsColor(btn_ColorCtrl.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } ); 
        
        
        btn_ColorE = new JButton();
        btn_ColorE.setBackground(state.getEdgeVisualizable().getColor());
        this.setDimensionComponent(btn_ColorE, dimBtnColors);
        btn_ColorE.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorE.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorE.getBackground()));
            	state.getEdgeVisualizable().setColor(btn_ColorE.getBackground());
            	state.getEdgeVisualizable().setLabelColor(btn_ColorE.getBackground());
            	intFrame.getController().compose();
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } );   
        
        
        btn_ColorF = new JButton();
        btn_ColorF.setBackground(state.getFaceVisualizable().getColor());
        this.setDimensionComponent(btn_ColorF, dimBtnColors);
        btn_ColorF.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorF.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorF.getBackground()));
            	state.getFaceVisualizable().setColor(btn_ColorF.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } ); 
        
        btn_ColorFid = new JButton();
        btn_ColorFid.setBackground(state.getFaceVisualizable().getLabelColor());
        this.setDimensionComponent(btn_ColorFid, dimBtnColors);
        btn_ColorFid.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorFid.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorFid.getBackground()));
            	state.getFaceVisualizable().setLabelColor(btn_ColorFid.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } );
        
                
        btn_ColorDA = new JButton();
        btn_ColorDA.setBackground(state.bgcolor);
        this.setDimensionComponent(btn_ColorDA, dimBtnColors);
        btn_ColorDA.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorDA.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorDA.getBackground()));
            	state.bgcolor = btn_ColorDA.getBackground();
            	intFrame.getView().getDrawingArea().setBackground(btn_ColorDA.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } );
        
        
        btn_ColorGrid = new JButton();
        btn_ColorGrid.setBackground(state.gridColor);
        this.setDimensionComponent(btn_ColorGrid, dimBtnColors);
        btn_ColorGrid.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) 
            {
            	btn_ColorGrid.setBackground(JColorChooser.showDialog(intFrame, dlgColorTitle, btn_ColorGrid.getBackground()));
            	state.gridColor = btn_ColorGrid.getBackground();
            	intFrame.getView().getDrawingArea().setGridColor(btn_ColorGrid.getBackground());
            	intFrame.getView().getDrawingArea().repaint();
            	setVisible(true);
            }
        } );
        
        
        //----------------------------------------------------------------------
        // panel ScaleFactor
        JPanel panelColors = new JPanel();
        panelColors.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgColors_msg3")));
        panelColors.setLayout(new GridLayout(7,2,0,5));
        this.setDimensionComponent(panelColors, new Dimension(305,250));
        
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg4")));
        panelColors.add(btn_ColorV);
        
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg5")));
        panelColors.add(btn_ColorCtrl);
        
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg6")));
        panelColors.add(btn_ColorE);
        
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg7")));
        panelColors.add(btn_ColorF);
                
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg8")));
        panelColors.add(btn_ColorFid);
        
        panelColors.add(new JLabel(bundle.getString("dlgColors_msg9")));
        panelColors.add(btn_ColorDA);

        panelColors.add(new JLabel(bundle.getString("dlgColors_msg10")));
        panelColors.add(btn_ColorGrid);


        //----------------------------------------------------------------------
        // panelNorth 
        JPanel panelNorth = new JPanel();
        panelNorth.setLayout(new BoxLayout(panelNorth, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelNorth, new Dimension(305,250));
        panelNorth.add(panelColors);
        
        //----------------------------------------------------------------------
        // panelButtons 
        JPanel panelButtons = new JPanel();
		FlowLayout layout2 = new FlowLayout(FlowLayout.CENTER);
		layout2.setHgap(20);
        panelButtons.setLayout(layout2);
        this.setDimensionComponent(panelButtons, new Dimension(280,35));
        panelButtons.add(btn_Close);
        
        //----------------------------------------------------------------------
        // The Container
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(BorderLayout.CENTER, panelNorth);
        container.add(BorderLayout.SOUTH,  panelButtons);
    }
    
//  ****************************************************************************
  	
  	/** Sets the dimensions for the components. */
  	private void setDimensionComponent(Component comp, Dimension dim)
  	{
  		comp.setSize(dim);
  		comp.setPreferredSize(dim);
  		comp.setMinimumSize(dim);
  		comp.setMaximumSize(dim);
  	}    
   
//  ****************************************************************************

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == btn_Close)
        {
        	this.setVisible(false);
        } 
    }

//  ****************************************************************************    
} //end       
        
      
         
    