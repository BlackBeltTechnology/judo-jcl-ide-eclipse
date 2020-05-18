package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

public class ExtendedCallProposalProvider extends AbstractScriptProposalProvider {

	public ExtendedCallProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		result.addAll(new LocalVariablesProposalCollector().getProposals(this, 
				context.getPreviousModel() == model ? null : context.getPreviousModel()));
		return result;
	}

}
