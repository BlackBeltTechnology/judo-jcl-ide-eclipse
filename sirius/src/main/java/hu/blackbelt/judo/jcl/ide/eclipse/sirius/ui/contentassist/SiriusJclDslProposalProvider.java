package hu.blackbelt.judo.jcl.ide.eclipse.sirius.ui.contentassist;

import static hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.acceptProposals;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.swt.graphics.Image;
import org.eclipse.xtext.Assignment;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.RuleCall;
import org.eclipse.xtext.ui.IImageHelper;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.RepeatedContentAssistProcessor.ModeAware;

import com.google.inject.Inject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionNameProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.FunctionParameterExpressionProposalProvider;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.SiriusJqlDslCompletionProposalFactory;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.ExpressionProposalProviderContext;
import hu.blackbelt.judo.meta.jcl.ui.contentassist.AbstractJclDslProposalProvider;

public class SiriusJclDslProposalProvider extends AbstractJclDslProposalProvider
		implements ModeAware, SiriusJqlDslCompletionProposalFactory {

	/*
	 * After reset, the RepeatedContentAssistProcessor will trigger a mode switch,
	 * so we need to have template mode first.
	 */
	private boolean templateMode = true;

	private ScriptProposalProviderContext context;

	@Inject
	IImageHelper imageHelper;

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

	@Override
	public void completeFunction_Name(EObject model, Assignment assignment, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
		acceptProposals(new ScriptFunctionNameProposalProvider(model, getContext(context)), context, acceptor);
	}
	
	@Override
	public void completeFunctionParameter_Expression(EObject model, Assignment assignment, ContentAssistContext context,
			ICompletionProposalAcceptor acceptor) {
		//acceptProposals(new FunctionParameterExpressionProposalProvider(model, getContext(context)), context, acceptor);
	}


	private void acceptProposals(AbstractProposalProvider<ScriptProposalProviderContext> provider,
			ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
		if (!templateMode) {
			AbstractProposalProvider.acceptProposals(this, provider, context, acceptor);
		}
	}

	@Override
	public ConfigurableCompletionProposal createCompletionProposal(String proposal, StyledString displayString, Image image, int priority, String prefix,
			ContentAssistContext context) {
		return (ConfigurableCompletionProposal) super.createCompletionProposal(proposal, displayString, image, priority, prefix, context);
	}

	@Override
	public void reset() {
		templateMode = true;
	}

	@Override
	public void nextMode() {
		templateMode = !templateMode;
	}

	@Override
	public boolean isLastMode() {
		return templateMode;
	}

	@Override
	public String getNextCategory() {
		return templateMode ? "Default proposals" : "Template proposals";
	}

	@Override
	public IImageHelper getImageHelper() {
		return imageHelper;
	}

}
