package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider {

	@Override
	public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new ScriptQualifiedNameElementCompletionProvider(model, context), context, acceptor);
	}

	@Override
	public void complete_ExtendedCall(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new ExtendedCallProposalProvider(model, context), context, acceptor);
	}
	
	@Override
	public void complete_FeatureHeadName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new FeatureHeadNameProposalProvider(model, context), context, acceptor);
	}
	
	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
	}
	

	private void acceptProposals(AbstractScriptProposalProvider provider, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		for (Proposal proposal : provider.getProposals()) {
			ICompletionProposal completionProposal = createCompletionProposal(proposal.getText(),
					new StyledString(proposal.getDisplayText()), null, proposal.getPriority(),
					proposal.getPrefix() != null ? proposal.getPrefix() : context.getPrefix(), context);
			acceptor.accept(completionProposal);
		}
	}

}
