package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.XtextSourceViewer;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider {

	private EObject getCurrentElem(ContentAssistContext context) {
		XtextSourceViewer viewer = (XtextSourceViewer) context.getViewer(); 
		return (EObject) viewer.getData("self");	
	}

	
}
