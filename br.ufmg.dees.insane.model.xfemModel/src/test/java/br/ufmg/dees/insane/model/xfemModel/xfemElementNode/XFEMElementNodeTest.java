package br.ufmg.dees.insane.model.xfemModel.xfemElementNode;

import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackInterior;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.CrackTip;
import br.ufmg.dees.insane.model.xfemModel.enrichmentItem.EnrichmentItem;

public class XFEMElementNodeTest extends TestCase {
	
	private CrackTip cTip;
	private CrackInterior cInt;
	private XFEMElementNode node;
	private String result; 

	protected void setUp() throws Exception {
		super.setUp();
		this.cTip = new CrackTip();
		this.cTip.setLabel("cTip1");
		this.cInt = new CrackInterior();
		this.cInt.setLabel("cInt1");
		this.node = new XFEMElementNode();
		this.result = " ";
	}

	protected void tearDown() throws Exception {
		super.tearDown();
		System.out.println("XFEMELEMENTNODE TEST");
		System.out.println(this.result.toString());
		//System.out.println(this.node.getEnrichmentItemListOfNode().get(0).getLabel());
		//System.out.println(this.node.getEnrichmentItemListOfNode().get(1).getLabel());
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode.getEnrichmentItemListOfNode()'
	 */
	public void testGetEnrichmentItemListOfNode() {
//		ListIterator<EnrichmentItem> enrItems = this.node.getEnrichmentItemListOfNode().listIterator();
//		while(enrItems.hasNext()){
//			EnrichmentItem enrItem = enrItems.next();
//			this.result.concat(String.valueOf(enrItem.getLabel()));
//		}
	}

	/*
	 * Test method for 'br.ufmg.dees.insane.model.xfemModel.xfemElementNode.XFEMElementNode.setEnrichmentItemListOfNode(EnrichmentItem)'
	 */
	public void testSetEnrichmentItemListOfNodeEnrichmentItem() {
		//this.node.setEnrichmentItemListOfNode(this.cTip);
		//this.node.setEnrichmentItemListOfNode(this.cInt);
	}

}
