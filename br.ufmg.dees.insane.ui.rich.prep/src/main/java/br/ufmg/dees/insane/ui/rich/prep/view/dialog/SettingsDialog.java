package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */ 
public class SettingsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
    private JButton btnCancel, btnOk;
    private JCheckBox chkVertexId = null;
    private JCheckBox chkCoords = null;
    private JCheckBox chkEdgeId = null;
    private JCheckBox chkFaceId = null;
    private JButton btnColorV = null;
    private JButton btnColorE = null;
    private JButton btnColorF = null;
    private Container container;
    private InterfacePrep intFrame;
    private PrepViewState state;

//	****************************************************************************  	
    
    public SettingsDialog(JInternalFrame parent)
	{
    	this.intFrame = (InterfacePrep)parent;
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();
    	initialize();
        this.setTitle("Element Settings");
        this.setSize(350, 140);
        this.setPreferredSize(new Dimension(350, 140));
		this.setMinimumSize(new Dimension(350, 140));
		this.setMaximumSize(new Dimension(350, 140));
        this.setLocationRelativeTo(this.intFrame);
        this.setVisible(true);  
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setAlwaysOnTop(true);
	}
    
//	****************************************************************************     
    
    public void initialize()
    {
    	// CheckBox
    	chkVertexId = new JCheckBox();
    	chkVertexId.setSelected(state.getVertexViewState().isLabelOn());
    	chkVertexId.setPreferredSize(new Dimension(60, 20));
    	chkVertexId.setText("Id on");
    	
    	chkCoords = new JCheckBox();
    	chkCoords.setSelected(state.getVertexViewState().isCoordsOn());
    	chkCoords.setPreferredSize(new Dimension(90, 20));
    	chkCoords.setText("Coords on");
    	
    	chkEdgeId = new JCheckBox();
    	chkEdgeId.setSelected(state.getEdgeViewState().isLabelOn());
    	chkEdgeId.setPreferredSize(new Dimension(60, 20));
    	chkEdgeId.setText("Id on");
    	
    	chkFaceId = new JCheckBox();
    	chkFaceId.setSelected(state.getFaceViewState().isLabelOn());
    	chkFaceId.setPreferredSize(new Dimension(60, 20));
    	chkFaceId.setText("Id on");

    	
        //----------------------------------------------------------------------
        // Buttons
        btnOk = new JButton("Ok");
        btnOk.setPreferredSize(new Dimension(75, 25));
        btnOk.addActionListener(this);
        getRootPane().setDefaultButton(btnOk);
        
        btnCancel = new JButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(75, 25));
        btnCancel.addActionListener(this);
        
        btnColorV = new JButton();
        btnColorV.setPreferredSize(new Dimension(40, 20));
        btnColorV.setBackground(state.getVertexViewState().getLabelColor());
        btnColorV.addActionListener(this);
        
        btnColorE = new JButton();
        btnColorE.setPreferredSize(new Dimension(40, 20));
        btnColorE.setBackground(state.getEdgeViewState().getLabelColor());
        btnColorE.addActionListener(this);
        
        btnColorF = new JButton();
        btnColorF.setPreferredSize(new Dimension(40, 20));
        btnColorF.setBackground(state.getFaceViewState().getLabelColor());
        btnColorF.addActionListener(this);

        //----------------------------------------------------------------------
        // Container
        container = getContentPane();
        container.add(BorderLayout.CENTER, this.getPanelMain());
        container.add(BorderLayout.SOUTH,  this.getPanelButtons());
	} 
    
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
        JPanel panelButtons = new JPanel();
        FlowLayout flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.CENTER);
        flow1.setHgap(15);
        panelButtons.setLayout(flow1);
        panelButtons.add(btnOk);
        panelButtons.add(btnCancel);
        
    	return panelButtons;
    }
    
//  **************************************************************************** 
    
    private JPanel getPanelVertex()
    {
        FlowLayout flow1;
        JPanel panelVertex = new JPanel();
        panelVertex.setLayout(new BoxLayout(panelVertex, BoxLayout.Y_AXIS));
		panelVertex.setBorder(BorderFactory.createTitledBorder(null, "Vertex", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
		panelVertex.setPreferredSize(new Dimension(100, 50));
		
        JPanel pVertexRow1 = new JPanel();
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(0);
        flow1.setVgap(0);
        pVertexRow1.setLayout(flow1);
        pVertexRow1.add(chkVertexId);
        pVertexRow1.add(btnColorV);
        
        JPanel pVertexRow2 = new JPanel();
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setHgap(0);
        flow1.setVgap(0);
        pVertexRow2.setLayout(flow1);
        pVertexRow2.add(chkCoords);
        
        panelVertex.add(pVertexRow1);
		panelVertex.add(pVertexRow2); 
		
    	return panelVertex;
    }
    
//  ****************************************************************************    

    private JPanel getPanelEdge()
    {
    	JPanel panelEdge = new JPanel();
    	FlowLayout flow2 = new FlowLayout();
    	flow2.setAlignment(FlowLayout.LEFT);
    	flow2.setHgap(0);
    	flow2.setVgap(0);
    	panelEdge.setLayout(flow2);
    	panelEdge.setPreferredSize(new Dimension(100, 50));
    	panelEdge.setBorder(BorderFactory.createTitledBorder(null, "Edge", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
    	panelEdge.add(chkEdgeId);
    	panelEdge.add(btnColorE);
    	
    	return panelEdge;
    }
    
//  ****************************************************************************
	
    private JPanel getPanelFace()
    {
    	JPanel panelFace = new JPanel();
    	FlowLayout flow3 = new FlowLayout();
    	flow3.setAlignment(FlowLayout.LEFT);
    	flow3.setHgap(0);
    	flow3.setVgap(0);
    	panelFace.setLayout(flow3);
    	panelFace.setPreferredSize(new Dimension(100, 50));
    	panelFace.setBorder(BorderFactory.createTitledBorder(null, "Face", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Dialog", Font.BOLD, 12), new Color(51, 51, 51)));
    	panelFace.add(chkFaceId);
    	panelFace.add(btnColorF);
    	
    	return panelFace;
    }  
    
//  ****************************************************************************
    
    private JPanel getPanelMain()
    {
        JPanel panelMain = new JPanel();
        panelMain.setLayout(new BoxLayout(panelMain, BoxLayout.X_AXIS));
        panelMain.add(this.getPanelVertex());
        panelMain.add(this.getPanelEdge());
        panelMain.add(this.getPanelFace());

    	return panelMain;
    }
    
//  ****************************************************************************

    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == btnOk)
        {
        	state.getVertexViewState().setLabelOn(chkVertexId.isSelected());
        	state.getVertexViewState().setCoordsOn(chkCoords.isSelected());
        	state.getEdgeViewState().setLabelOn(chkEdgeId.isSelected());
        	intFrame.getView().getDrawingArea().repaint();
        	this.setVisible(false);
        }
        else if (e.getSource() == btnColorV)
        {
        	btnColorV.setBackground(JColorChooser.showDialog(this, "Vertex Id Color", btnColorV.getBackground()));
        	state.getVertexViewState().setLabelColor(btnColorV.getBackground());
        	intFrame.getView().getDrawingArea().repaint();
        }
        else if (e.getSource() == btnColorE)
        {
        	btnColorE.setBackground(JColorChooser.showDialog(this, "Vertex Id Color", btnColorE.getBackground()));
        	state.getEdgeViewState().setLabelColor(btnColorE.getBackground());
        	intFrame.getView().getDrawingArea().repaint();
        }
        else if (e.getSource() == btnColorF)
        {
        	
        }
        else
        {
        	this.setVisible(false);
        }  
    }// fim do método actionPerformed
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new SettingsDialog(null);
    }
    
//	****************************************************************************   
}//end of this class


