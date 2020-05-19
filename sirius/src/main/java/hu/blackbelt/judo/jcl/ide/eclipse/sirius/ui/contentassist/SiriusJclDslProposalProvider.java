package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.TextStyle;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.PluginImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext.Builder;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.PrefixMatcher;

import com.google.inject.Inject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider {

	private ScriptProposalProviderContext context;
	private static final String IMAGE_LOCATION = "platform:/plugin/hu.blackbelt.judo.meta.esm.designer/%s";
	@Inject
	PluginImageHelper imageHelper;

	private ScriptProposalProviderContext getContext(ContentAssistContext contentAssistContext) {
		if (context == null) {
			context = new ScriptProposalProviderContext(contentAssistContext);
		}
		return context;
	}

	@Override
	public void complete_QualifiedNameElement(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new ScriptQualifiedNameElementCompletionProvider(model, getContext(context)), context,
				acceptor);
	}

	@Override
	public void complete_ExtendedCall(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new ExtendedCallProposalProvider(model, getContext(context)), context, acceptor);
	}

	@Override
	public void complete_FeatureHeadName(EObject model, RuleCall ruleCall, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		acceptProposals(new FeatureHeadNameProposalProvider(model, getContext(context)), context, acceptor);
	}

	@Override
	public void completeKeyword(Keyword keyword, ContentAssistContext contentAssistContext,
			ICompletionProposalAcceptor acceptor) {
//		super.completeKeyword(keyword, contentAssistContext, acceptor);

	}

	private void acceptProposals(AbstractProposalProvider<ScriptProposalProviderContext> provider,
			ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
		ContentAssistContext newContext = context;
		for (Proposal proposal : provider.getProposals()) {
			if (proposal.getPrefixMatcher() != null) {
				newContext = context.copy().setMatcher(proposal.getPrefixMatcher()).toContext();
			}
			ICompletionProposal completionProposal = createCompletionProposal(proposal.getText(),
					new StyledString(proposal.getDisplayText()),
					proposal.getImage() != null
							? imageHelper.getImage(String.format(IMAGE_LOCATION, proposal.getImage()))
							: null,
					proposal.getPriority(), proposal.getPrefix() != null ? proposal.getPrefix() + newContext.getPrefix()
							: newContext.getPrefix(),
					newContext);
			acceptor.accept(completionProposal);
		}
	}

}
