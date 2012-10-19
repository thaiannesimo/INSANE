package br.ufmg.dees.insane.xyzPlotJOGL.view.dialog;

import javax.swing.JFrame;

import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;

public class ControlSequenceDialog extends JFrame{

	private InternalInterfaceXYZPlotJOGL intFrame;
	
	public ControlSequenceDialog(InternalInterfaceXYZPlotJOGL intFrame){
		this.intFrame = intFrame;
		init();
	}
	
	private void init(){
		this.setLocationRelativeTo(intFrame);
		this.setSize(100, 100);
		
	}

	
}
