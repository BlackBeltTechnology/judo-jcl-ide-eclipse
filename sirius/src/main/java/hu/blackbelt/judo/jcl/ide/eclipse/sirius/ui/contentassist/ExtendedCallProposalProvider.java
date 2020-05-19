package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;

public class ExtendedCallProposalProvider extends AbstractProposalProvider<ScriptProposalProviderContext> {

	public ExtendedCallProposalProvider(EObject model, ScriptProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		result.addAll(new LocalVariablesProposalCollector().getProposals(context, 
				context.getContentAssistContext().getPreviousModel() == xtextModel ? null : context.getContentAssistContext().getPreviousModel()));
		return result;
	}

}
