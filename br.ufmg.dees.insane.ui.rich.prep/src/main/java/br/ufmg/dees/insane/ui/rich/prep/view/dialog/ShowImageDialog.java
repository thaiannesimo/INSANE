package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 */ 
public class ShowImageDialog extends JDialog {
	
	private static final long serialVersionUID = 1L;
	private LoadImage loadImage;
	private JPanel panelCentral;
    private String txt_img;

//  ****************************************************************************
	
    public ShowImageDialog(JDialog owner, String titulo, String txt_fig)
	{
		super(owner, titulo, true);
		this.txt_img = txt_fig;
		setLayout(new BorderLayout());
		add(getCentralPanel(), BorderLayout.CENTER );
		pack();
		this.setLocationRelativeTo(owner);
		//this.setLocation(owner.getX() + owner.getWidth() + 5, owner.getY());
		setAlwaysOnTop(true);
		setVisible(true);
	}
	
//  ****************************************************************************	
	
	private JPanel getCentralPanel()
	{
	    panelCentral = new JPanel();
	    panelCentral.setLayout(new FlowLayout(FlowLayout.CENTER));
	    panelCentral.setBorder(BorderFactory.createEtchedBorder());
	    panelCentral.setBackground(Color.BLACK);
	    loadImage = new LoadImage(txt_img);
	    panelCentral.add(loadImage);
	    return panelCentral;
	}
	

//  ****************************************************************************
}

