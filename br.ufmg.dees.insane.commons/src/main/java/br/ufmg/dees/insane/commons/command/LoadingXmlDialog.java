package br.ufmg.dees.insane.commons.command;

import br.ufmg.dees.insane.commons.dialogs.XmlDialog;
import br.ufmg.dees.insane.persistence.HEDSPersistence;

public class LoadingXmlDialog implements Runnable{
	private HEDSPersistence p;
	private XmlDialog Dlg;
	
	public void run() {
		if (Dlg == null){
			p.fillFile();
		} else {
			Dlg.run();
			p.fillFile();
				
		}		
	}

	public HEDSPersistence getP() {
		return p;
	}

	public void setP(HEDSPersistence p) {
		this.p = p;
	}

	public XmlDialog getDlg() {
		return Dlg;
	}

	public void setDlg(XmlDialog dlg) {
		Dlg = dlg;
	}

	public LoadingXmlDialog(HEDSPersistence p, XmlDialog dlg) {
		super();
		this.p = p;
		Dlg = dlg;
	}

}
